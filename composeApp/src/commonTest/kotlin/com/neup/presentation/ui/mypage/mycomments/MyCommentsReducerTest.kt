package com.neup.presentation.ui.mypage.mycomments

import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsMutation
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiAction
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyCommentsReducerTest {
    private val comment = DummyData.dummyMyComments.items.first().copy(id = 5L)
    private val otherComment = comment.copy(id = 4L)
    private val firstPage = CursorPageUiModel(
        items = listOf(comment, otherComment),
        nextCursor = "4"
    )
    private val loadedState = MyCommentsUiState(loadState = LoadState.Loaded(firstPage))

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val loadingState = MyCommentsUiState()

        val firstState = reduce(loadingState, MyCommentsMutation.MyCommentsLoaded(firstPage))

        assertEquals(loadedState, firstState)
        assertEquals(
            LoadState.Failed,
            reduce(loadingState, MyCommentsMutation.MyCommentsLoadFailed).loadState
        )
    }

    @Test
    fun `끝까지 내리면 다음 목록을 부르고 부르는 동안에는 다시 부르지 않는다`() {
        val loadingState = reduce(loadedState, MyCommentsUiAction.EndReach)

        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isEndReachEnabled)
        assertFalse(loadingState.isLoadMoreEnabled)
        assertEquals(loadingState, reduce(loadingState, MyCommentsUiAction.EndReach))
    }

    @Test
    fun `마지막 목록이거나 아직 불러오지 않았으면 더 부르지 않는다`() {
        val lastPageState = MyCommentsUiState(
            loadState = LoadState.Loaded(firstPage.copy(nextCursor = null))
        )
        val states = listOf(lastPageState, MyCommentsUiState())

        states.forEach { state ->
            assertEquals(state, reduce(state, MyCommentsUiAction.EndReach))
            assertEquals(state, reduce(state, MyCommentsUiAction.LoadMoreClick))
        }
    }

    @Test
    fun `다음 목록은 겹치는 것을 빼고 뒤에 붙인다`() {
        val nextComment = comment.copy(id = 3L)
        val nextPage = CursorPageUiModel(
            items = listOf(otherComment, nextComment),
            nextCursor = null
        )
        val loadingState = reduce(loadedState, MyCommentsUiAction.EndReach)

        val nextState = reduce(loadingState, MyCommentsMutation.NextMyCommentsLoaded(nextPage))

        val combinedPage = nextState.loadState.loadedValue
        assertEquals(
            listOf(comment, otherComment, nextComment),
            combinedPage?.items
        )
        assertFalse(nextState.isListLoading)
        assertFalse(nextState.isLoadMoreEnabled)
    }

    @Test
    fun `이어서 불러오지 못하면 보던 목록을 남기고 더 보기로만 다시 부른다`() {
        val loadingState = reduce(loadedState, MyCommentsUiAction.EndReach)
        val failedState = reduce(loadingState, MyCommentsMutation.NextMyCommentsLoadFailed)

        val retryingState = reduce(failedState, MyCommentsUiAction.LoadMoreClick)

        assertEquals(firstPage, failedState.loadState.loadedValue)
        assertFalse(reduce(failedState, MyCommentsUiAction.EndReach).isListLoading)
        assertTrue(retryingState.isListLoading)
        assertFalse(retryingState.isListLoadFailed)
    }

    @Test
    fun `새로 쓴 댓글은 맨 앞에 넣고 지운 댓글은 뺀다`() {
        val newComment = comment.copy(id = 9L)

        val createdState = reduce(loadedState, MyCommentsMutation.MyCommentCreated(newComment))
        val deletedState = reduce(createdState, MyCommentsMutation.MyCommentDeleted(comment.id))

        assertEquals(
            listOf(newComment, comment, otherComment),
            createdState.loadState.loadedValue?.items
        )
        assertEquals(
            listOf(newComment, otherComment),
            deletedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `글이 지워지면 그 글에 쓴 댓글만 빼고 이름이 바뀌면 그 글의 이름만 바꾼다`() {
        val otherPostComment = comment.copy(id = 3L, postId = 99L)
        val page = firstPage.copy(items = listOf(comment, otherComment, otherPostComment))
        val state = MyCommentsUiState(loadState = LoadState.Loaded(page))
        val updatedPost = DummyData.dummyPostDetail.copy(id = 99L, subjectName = "새 이름")

        val deletedState = reduce(state, MyCommentsMutation.PostDeleted(comment.postId))
        val updatedState = reduce(state, MyCommentsMutation.PostUpdated(updatedPost))

        assertEquals(listOf(otherPostComment), deletedState.loadState.loadedValue?.items)
        assertEquals(
            listOf(comment, otherComment, otherPostComment.copy(subjectName = "새 이름")),
            updatedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `불러오기 전에 온 변화는 버린다`() {
        val mutations = listOf(
            MyCommentsMutation.PostUpdated(DummyData.dummyPostDetail),
            MyCommentsMutation.PostDeleted(comment.postId),
            MyCommentsMutation.MyCommentCreated(comment),
            MyCommentsMutation.MyCommentDeleted(comment.id)
        )

        mutations.forEach { mutation ->
            assertEquals(MyCommentsUiState(), reduce(MyCommentsUiState(), mutation))
        }
    }
}