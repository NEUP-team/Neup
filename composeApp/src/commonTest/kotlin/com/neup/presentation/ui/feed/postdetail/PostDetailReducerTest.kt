package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailData
import com.neup.presentation.ui.feed.postdetail.model.PostDetailDialog
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.PostReportReason
import com.neup.presentation.ui.feed.postdetail.model.withHighlightedComment
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.loadedValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class PostDetailReducerTest {
    private val post = DummyData.dummyPostDetail.copy(
        id = 1L,
        hooks = listOf(PostHook.COMFORT),
        thanksCount = 12,
        commentCount = 2,
        isThanked = false,
        isBookmarked = false,
        isMine = false
    )
    private val myComment = comment(id = 10L, isMine = true)
    private val otherComment = comment(id = 11L, isMine = false)
    private val data = PostDetailData(
        post = post,
        relatedPosts = CursorPageUiModel(items = emptyList(), nextCursor = null),
        comments = CursorPageUiModel(items = listOf(myComment, otherComment), nextCursor = "11")
    )
    private val loadedState = PostDetailUiState(
        loginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "모카",
            isNicknameConfirmed = true
        ),
        loadState = LoadState.Loaded(data)
    )

    @Test
    fun `글을 불러온 결과를 상태로 구분한다`() {
        val loadingState = PostDetailUiState(loginState = loadedState.loginState)

        val firstState = reduce(loadingState, PostDetailMutation.PostDetailLoaded(data))
        val notFoundState = reduce(loadingState, PostDetailMutation.PostDetailNotFound)
        val failedState = reduce(loadingState, PostDetailMutation.PostDetailLoadFailed)

        assertEquals(loadedState, firstState)
        assertEquals(LoadState.NotFound, notFoundState.loadState)
        assertEquals(LoadState.Failed, failedState.loadState)
    }

    @Test
    fun `글을 불러오기 전에는 반응하거나 지울 수 없다`() {
        val loadingState = loadedState.copy(loadState = LoadState.Loading)
        val actions = listOf(
            PostDetailUiAction.ThanksClick,
            PostDetailUiAction.ThanksCancelClick,
            PostDetailUiAction.BookmarkClick,
            PostDetailUiAction.BookmarkCancelClick,
            PostDetailUiAction.PostDeleteConfirm,
            PostDetailUiAction.CommentsEndReach,
            PostDetailUiAction.CommentsLoadMoreClick
        )

        actions.forEach { action -> assertEquals(loadingState, reduce(loadingState, action)) }
    }

    @Test
    fun `요청 중에는 어떤 요청도 새로 시작하지 않는다`() {
        val requestingState = loadedState(data.copy(post = post.copy(isMine = true))).copy(
            isCommentInputFilled = true,
            selectedReportReason = PostReportReason.ABUSE,
            deleteTargetCommentId = myComment.id,
            isRequesting = true
        )
        val actions = listOf(
            PostDetailUiAction.ThanksClick,
            PostDetailUiAction.ThanksCancelClick,
            PostDetailUiAction.BookmarkClick,
            PostDetailUiAction.BookmarkCancelClick,
            PostDetailUiAction.CommentSubmitClick,
            PostDetailUiAction.PostReportConfirm,
            PostDetailUiAction.PostDeleteConfirm,
            PostDetailUiAction.CommentDeleteConfirm,
            PostDetailUiAction.CommentReportConfirm
        )

        actions.forEach { action -> assertEquals(requestingState, reduce(requestingState, action)) }
    }

    @Test
    fun `반응을 취소하거나 담아 두면 요청을 시작하고 결과를 글에 반영한다`() {
        val cancelState = reduce(loadedState, PostDetailUiAction.ThanksCancelClick)
        val bookmarkState = reduce(loadedState, PostDetailUiAction.BookmarkClick)
        val bookmarkedState = reduce(
            bookmarkState,
            PostDetailMutation.BookmarkChanged(isBookmarked = true)
        )

        assertTrue(cancelState.isRequesting)
        assertTrue(bookmarkState.isRequesting)
        assertTrue(reduce(loadedState, PostDetailUiAction.BookmarkCancelClick).isRequesting)
        assertFalse(bookmarkedState.isRequesting)
        assertEquals(true, bookmarkedState.loadState.loadedValue?.post?.isBookmarked)
    }

    @Test
    fun `로그인 확인 중에는 반응과 댓글과 신고를 막지 않는다`() {
        val checkingState = loadedState.copy(
            loginState = LoginState.Checking,
            isCommentInputFilled = true
        )

        assertTrue(reduce(checkingState, PostDetailUiAction.ThanksClick).isRequesting)
        assertTrue(reduce(checkingState, PostDetailUiAction.CommentSubmitClick).isRequesting)
        assertEquals(
            PostDetailDialog.POST_REPORT,
            reduce(checkingState, PostDetailUiAction.PostReportClick).dialog
        )
    }

    @Test
    fun `댓글은 적었을 때만 올릴 수 있다`() {
        val inputEdited = PostDetailMutation.CommentInputEdited(isFilled = true)

        val filledState = reduce(loadedState, inputEdited)
        val clearedState = reduce(
            filledState,
            PostDetailMutation.CommentInputEdited(isFilled = false)
        )

        assertTrue(reduce(filledState, PostDetailUiAction.CommentSubmitClick).isRequesting)
        assertEquals(clearedState, reduce(clearedState, PostDetailUiAction.CommentSubmitClick))
    }

    @Test
    fun `댓글을 올리는 동안에는 따로 보여 주고 목록과 댓글 수는 그대로 둔다`() {
        val submittingComment = comment(id = 0L, isMine = true)
        val filledState = loadedState.copy(isCommentInputFilled = true)

        val submittingState = reduce(
            reduce(filledState, PostDetailUiAction.CommentSubmitClick),
            PostDetailMutation.CommentSubmitStarted(submittingComment)
        )

        assertEquals(submittingComment, submittingState.submittingComment)
        assertEquals(loadedState.loadState, submittingState.loadState)
        assertTrue(submittingState.isRequesting)
        assertFalse(submittingState.isCommentSubmitEnabled)
    }

    @Test
    fun `댓글이 올라가면 올리는 중 댓글을 빼고 목록에 한 번만 넣는다`() {
        val createdComment = comment(id = 12L, isMine = true)
        val submittingState = loadedState.copy(
            isRequesting = true,
            submittingComment = createdComment.copy(id = 0L)
        )

        val createdState = reduce(
            submittingState,
            PostDetailMutation.CommentCreated(createdComment)
        )

        assertNull(createdState.submittingComment)
        assertFalse(createdState.isRequesting)
        assertEquals(
            listOf(myComment, otherComment, createdComment),
            createdState.loadState.loadedValue?.comments?.items
        )
    }

    @Test
    fun `댓글을 올리지 못하면 올리는 중 댓글만 빼고 원래대로 돌아간다`() {
        val submittingState = reduce(
            loadedState.copy(isRequesting = true),
            PostDetailMutation.CommentSubmitStarted(comment(id = 0L, isMine = true))
        )

        assertEquals(loadedState, reduce(submittingState, PostDetailMutation.RequestFailed))
    }

    @Test
    fun `댓글을 올리는 동안 이어서 불러온 댓글이 와도 올리는 중 댓글은 남는다`() {
        val submittingComment = comment(id = 0L, isMine = true)
        val submittingState = reduce(
            loadedState.copy(isRequesting = true),
            PostDetailMutation.CommentSubmitStarted(submittingComment)
        )
        val nextComments = CursorPageUiModel(
            items = listOf(comment(id = 12L, isMine = false)),
            nextCursor = null
        )

        val nextState = reduce(
            submittingState,
            PostDetailMutation.NextCommentsLoaded(nextComments)
        )

        assertEquals(submittingComment, nextState.submittingComment)
        assertTrue(nextState.isRequesting)
    }

    @Test
    fun `자료는 펼치고 접을 수 있고 여러 개를 함께 펼칠 수 있다`() {
        val firstState = reduce(loadedState, PostDetailUiAction.GuideToggle(guideOrder = 1))
        val bothState = reduce(firstState, PostDetailUiAction.GuideToggle(guideOrder = 2))
        val closedState = reduce(bothState, PostDetailUiAction.GuideToggle(guideOrder = 1))

        assertEquals(setOf(1, 2), bothState.expandedGuideOrders)
        assertEquals(setOf(2), closedState.expandedGuideOrders)
    }

    @Test
    fun `글 지우기는 확인해야 요청하고 닫으면 그대로다`() {
        val myPostState = loadedState(data.copy(post = post.copy(isMine = true)))
        val openedState = reduce(myPostState, PostDetailUiAction.PostDeleteClick)

        val confirmedState = reduce(openedState, PostDetailUiAction.PostDeleteConfirm)

        assertEquals(PostDetailDialog.POST_DELETE, openedState.dialog)
        assertFalse(openedState.isRequesting)
        assertEquals(myPostState, reduce(openedState, PostDetailUiAction.PostDeleteDismiss))
        assertNull(confirmedState.dialog)
        assertTrue(confirmedState.isRequesting)
    }

    @Test
    fun `댓글 지우기는 고른 댓글을 기억하고 확인하거나 닫으면 잊는다`() {
        val deleteClick = PostDetailUiAction.CommentDeleteClick(myComment.id)
        val openedState = reduce(loadedState, deleteClick)

        val confirmedState = reduce(openedState, PostDetailUiAction.CommentDeleteConfirm)

        assertEquals(PostDetailDialog.COMMENT_DELETE, openedState.dialog)
        assertEquals(myComment.id, openedState.deleteTargetCommentId)
        assertEquals(loadedState, reduce(openedState, PostDetailUiAction.CommentDeleteDismiss))
        assertEquals(loadedState.copy(isRequesting = true), confirmedState)
        assertEquals(
            loadedState,
            reduce(loadedState, PostDetailUiAction.CommentDeleteConfirm)
        )
    }

    @Test
    fun `댓글 신고는 이유를 골라야 보내고 신고한 댓글을 기억한다`() {
        val reportClick = PostDetailUiAction.CommentReportClick(otherComment.id)
        val reasonSelect = PostDetailUiAction.ReportReasonSelect(PostReportReason.SPAM)
        val openedState = reduce(loadedState, reportClick)
        val selectedState = reduce(openedState, reasonSelect)

        val confirmedState = reduce(selectedState, PostDetailUiAction.CommentReportConfirm)
        val reportedState = reduce(
            confirmedState,
            PostDetailMutation.CommentReported(otherComment.id)
        )

        assertEquals(PostDetailDialog.COMMENT_REPORT, openedState.dialog)
        assertEquals(openedState, reduce(openedState, PostDetailUiAction.CommentReportConfirm))
        assertTrue(confirmedState.isRequesting)
        assertNull(confirmedState.reportTargetCommentId)
        assertFalse(reportedState.isRequesting)
        assertEquals(setOf(otherComment.id), reportedState.reportedCommentIds)
        assertEquals(loadedState, reduce(openedState, PostDetailUiAction.CommentReportDismiss))
    }

    @Test
    fun `글 신고에서 고른 이유는 댓글 신고로 넘어가지 않는다`() {
        val selectedState = loadedState.copy(selectedReportReason = PostReportReason.ABUSE)
        val reportClick = PostDetailUiAction.CommentReportClick(otherComment.id)

        assertNull(reduce(selectedState, reportClick).selectedReportReason)
    }

    @Test
    fun `글을 신고하면 신고한 글로 표시하고 요청이 끝난다`() {
        val requestingState = loadedState.copy(isRequesting = true)

        val reportedState = reduce(requestingState, PostDetailMutation.PostReported)

        assertEquals(loadedState.copy(isPostReported = true), reportedState)
    }

    @Test
    fun `확인 창이나 로그인 안내, 이용 제한 안내가 떠 있으면 창이 있는 것으로 본다`() {
        val dialogState = reduce(loadedState, PostDetailUiAction.PostDeleteClick)
        val guideState = reduce(
            loadedState,
            PostDetailMutation.LoginGuideChanged(isVisible = true)
        )
        val restrictionState = reduce(
            loadedState,
            PostDetailMutation.RestrictionNoticeChanged(isVisible = true)
        )

        assertFalse(loadedState.isAnyDialogVisible)
        assertTrue(dialogState.isAnyDialogVisible)
        assertTrue(guideState.isAnyDialogVisible)
        assertTrue(restrictionState.isAnyDialogVisible)
    }

    @Test
    fun `로그아웃하면 보던 글은 남고 로그인 상태만 바뀐다`() {
        val mutation = PostDetailMutation.LoginStateChanged(LoginState.LoggedOut)

        assertEquals(
            loadedState.copy(loginState = LoginState.LoggedOut),
            reduce(loadedState, mutation)
        )
    }

    @Test
    fun `비슷한 최애는 나중에 와도 보던 글과 댓글을 바꾸지 않는다`() {
        val relatedPosts = CursorPageUiModel(items = DummyData.dummyPosts, nextCursor = null)
        val mutation = PostDetailMutation.RelatedPostsLoaded(relatedPosts)

        val relatedState = reduce(loadedState, mutation)

        assertEquals(loadedState(data.copy(relatedPosts = relatedPosts)), relatedState)
        assertEquals(PostDetailUiState(), reduce(PostDetailUiState(), mutation))
    }

    @Test
    fun `댓글이 더 없거나 부르는 중이면 다시 부르지 않는다`() {
        val lastComments = data.comments.copy(nextCursor = null)
        val states = listOf(
            loadedState(data.copy(comments = lastComments)),
            loadedState.copy(isCommentListLoading = true)
        )

        states.forEach { state ->
            assertEquals(state, reduce(state, PostDetailUiAction.CommentsEndReach))
            assertEquals(state, reduce(state, PostDetailUiAction.CommentsLoadMoreClick))
        }
    }

    @Test
    fun `로그아웃 상태에서는 반응과 댓글과 신고를 시작하지 않는다`() {
        val loggedOutState = loadedState.copy(
            loginState = LoginState.LoggedOut,
            isCommentInputFilled = true
        )
        val actions = listOf(
            PostDetailUiAction.ThanksClick,
            PostDetailUiAction.BookmarkClick,
            PostDetailUiAction.CommentSubmitClick,
            PostDetailUiAction.PostReportClick,
            PostDetailUiAction.CommentReportClick(otherComment.id)
        )

        actions.forEach { action -> assertEquals(loggedOutState, reduce(loggedOutState, action)) }
    }

    @Test
    fun `내 글에는 반응할 수 없고 남의 글은 지울 수 없다`() {
        val myPostState = loadedState(data.copy(post = post.copy(isMine = true)))

        assertFalse(reduce(myPostState, PostDetailUiAction.ThanksClick).isRequesting)
        assertFalse(reduce(myPostState, PostDetailUiAction.BookmarkClick).isRequesting)
        assertTrue(reduce(myPostState, PostDetailUiAction.PostDeleteConfirm).isRequesting)
        assertFalse(reduce(loadedState, PostDetailUiAction.PostDeleteConfirm).isRequesting)
    }

    @Test
    fun `요청하는 동안에는 다른 요청을 막고 실패하면 다시 할 수 있다`() {
        val requestingState = reduce(loadedState, PostDetailUiAction.ThanksClick)
        val failedState = reduce(requestingState, PostDetailMutation.RequestFailed)

        assertTrue(requestingState.isRequesting)
        assertFalse(requestingState.isBookmarkRequestEnabled)
        assertEquals(loadedState, failedState)
    }

    @Test
    fun `덕분에 빠졌어요를 누르면 내 댓글에만 표시가 붙는다`() {
        val mutation = PostDetailMutation.ThanksChanged(thanksCount = 13, isThanked = true)

        val changedData = reduce(loadedState, mutation).loadState.loadedValue

        assertEquals(post.copy(thanksCount = 13, isThanked = true), changedData?.post)
        assertEquals(
            listOf(myComment.copy(hasSentThanks = true), otherComment),
            changedData?.comments?.items
        )
    }

    @Test
    fun `댓글을 쓰거나 지우면 목록과 댓글 수가 함께 바뀐다`() {
        val newComment = comment(id = 12L, isMine = true)

        val createdState = reduce(loadedState, PostDetailMutation.CommentCreated(newComment))
        val deletedState = reduce(createdState, PostDetailMutation.CommentDeleted(myComment.id))

        val createdData = createdState.loadState.loadedValue
        val deletedData = deletedState.loadState.loadedValue
        assertEquals(listOf(myComment, otherComment, newComment), createdData?.comments?.items)
        assertEquals(3, createdData?.post?.commentCount)
        assertEquals(listOf(otherComment, newComment), deletedData?.comments?.items)
        assertEquals(2, deletedData?.post?.commentCount)
    }

    @Test
    fun `이어서 불러온 댓글은 겹치지 않게 오래된 순서로 넣는다`() {
        val newComment = comment(id = 13L, isMine = true)
        val nextComment = comment(id = 12L, isMine = false)
        val createdState = reduce(loadedState, PostDetailMutation.CommentCreated(newComment))
        val nextComments = CursorPageUiModel(
            items = listOf(nextComment, newComment),
            nextCursor = null
        )

        val loadingState = reduce(createdState, PostDetailUiAction.CommentsEndReach)

        val nextState = reduce(loadingState, PostDetailMutation.NextCommentsLoaded(nextComments))

        assertFalse(nextState.isCommentListLoading)
        assertEquals(
            listOf(myComment, otherComment, nextComment, newComment),
            nextState.loadState.loadedValue?.comments?.items
        )
    }

    @Test
    fun `댓글을 이어서 불러오지 못하면 더 보기로만 다시 부른다`() {
        val loadingState = reduce(loadedState, PostDetailUiAction.CommentsEndReach)
        val failedState = reduce(loadingState, PostDetailMutation.NextCommentsLoadFailed)
        val retryingState = reduce(failedState, PostDetailUiAction.CommentsLoadMoreClick)

        assertTrue(loadingState.isCommentListLoading)
        assertFalse(reduce(failedState, PostDetailUiAction.CommentsEndReach).isCommentListLoading)
        assertTrue(retryingState.isCommentListLoading)
        assertFalse(retryingState.isCommentListLoadFailed)
    }

    @Test
    fun `신고는 이유를 골라야 보내고 다시 열면 고른 이유를 지운다`() {
        val openedState = reduce(loadedState, PostDetailUiAction.PostReportClick)
        val reasonSelect = PostDetailUiAction.ReportReasonSelect(PostReportReason.ABUSE)
        val selectedState = reduce(openedState, reasonSelect)
        val dismissedState = reduce(selectedState, PostDetailUiAction.PostReportDismiss)
        val reopenedState = reduce(dismissedState, PostDetailUiAction.PostReportClick)

        assertFalse(reduce(openedState, PostDetailUiAction.PostReportConfirm).isRequesting)
        assertTrue(reduce(selectedState, PostDetailUiAction.PostReportConfirm).isRequesting)
        assertNull(reopenedState.selectedReportReason)
    }

    @Test
    fun `글을 고치면 포인트가 겹치지 않는 비슷한 최애는 빠진다`() {
        val relatedPost = DummyData.dummyPosts.first().copy(
            id = 2L,
            hooks = listOf(PostHook.COMFORT)
        )
        val otherPost = relatedPost.copy(id = 3L, hooks = listOf(PostHook.WORLDVIEW))
        val relatedPosts = CursorPageUiModel(
            items = listOf(relatedPost, otherPost),
            nextCursor = null
        )
        val relatedState = loadedState(data.copy(relatedPosts = relatedPosts))
        val updatedPost = post.copy(hooks = listOf(PostHook.WORLDVIEW))

        val updatedState = reduce(relatedState, PostDetailMutation.PostUpdated(updatedPost))

        val updatedData = updatedState.loadState.loadedValue
        assertEquals(updatedPost, updatedData?.post)
        assertEquals(listOf(otherPost), updatedData?.relatedPosts?.items)
    }

    @Test
    fun `다른 글이 바뀌면 보던 글은 그대로 둔다`() {
        val mutation = PostDetailMutation.PostUpdated(post.copy(id = 99L))

        assertEquals(loadedState, reduce(loadedState, mutation))
    }

    @Test
    fun `눌러서 온 댓글은 맨 위에 한 번만 보이고 나머지는 원래 순서다`() {
        val farComment = comment(id = 30L, isMine = true)

        val farData = data.withHighlightedComment(farComment)
        val nearData = data.withHighlightedComment(otherComment)

        assertEquals(listOf(farComment, myComment, otherComment), farData.comments.items)
        assertEquals(listOf(otherComment, myComment), nearData.comments.items)
        assertEquals(data.comments.nextCursor, farData.comments.nextCursor)
        assertEquals(post, farData.post)
    }

    @Test
    fun `이어서 불러온 목록에 눌러서 온 댓글이 있어도 맨 위에 한 번만 보인다`() {
        val farComment = comment(id = 30L, isMine = true)
        val nextComment = comment(id = 12L, isMine = false)
        val lastComment = comment(id = 31L, isMine = false)
        val nextComments = CursorPageUiModel(
            items = listOf(nextComment, farComment, lastComment),
            nextCursor = null
        )

        val nextState = reduce(
            loadedState(data.withHighlightedComment(farComment)),
            PostDetailMutation.NextCommentsLoaded(nextComments)
        )

        assertEquals(
            listOf(farComment, myComment, otherComment, nextComment, lastComment),
            nextState.loadState.loadedValue?.comments?.items
        )
    }

    @Test
    fun `눌러서 온 댓글을 지우면 댓글 수가 하나만 줄고 나머지는 남는다`() {
        val farComment = comment(id = 30L, isMine = true)
        val state = loadedState(data.withHighlightedComment(farComment))

        val deletedState = reduce(state, PostDetailMutation.CommentDeleted(farComment.id))

        val deletedData = deletedState.loadState.loadedValue
        assertEquals(listOf(myComment, otherComment), deletedData?.comments?.items)
        assertEquals(1, deletedData?.post?.commentCount)
    }

    @Test
    fun `덕분에 빠졌어요를 누르면 눌러서 온 내 댓글에도 표시가 붙는다`() {
        val farComment = comment(id = 30L, isMine = true)
        val state = loadedState(data.withHighlightedComment(farComment))
        val mutation = PostDetailMutation.ThanksChanged(thanksCount = 13, isThanked = true)

        val changedData = reduce(state, mutation).loadState.loadedValue

        assertEquals(
            farComment.copy(hasSentThanks = true),
            changedData?.comments?.items?.first()
        )
    }

    private fun loadedState(data: PostDetailData): PostDetailUiState =
        loadedState.copy(loadState = LoadState.Loaded(data))

    private fun comment(id: Long, isMine: Boolean): PostCommentUiModel = PostCommentUiModel(
        id = id,
        authorNickname = "모카",
        content = "저도 빠졌어요.",
        isPostAuthor = false,
        hasSentThanks = false,
        isMine = isMine,
        createdAt = Instant.fromEpochSeconds(id)
    )
}