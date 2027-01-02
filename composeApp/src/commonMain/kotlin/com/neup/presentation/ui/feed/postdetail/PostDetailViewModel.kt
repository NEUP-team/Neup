package com.neup.presentation.ui.feed.postdetail

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.model.PostReportCreateBoard
import com.neup.domain.feature.post.usecase.AddBookmarkUseCase
import com.neup.domain.feature.post.usecase.CancelThanksUseCase
import com.neup.domain.feature.post.usecase.CreateCommentUseCase
import com.neup.domain.feature.post.usecase.DeleteCommentUseCase
import com.neup.domain.feature.post.usecase.DeletePostUseCase
import com.neup.domain.feature.post.usecase.GetCommentUseCase
import com.neup.domain.feature.post.usecase.GetCommentsUseCase
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.GetRelatedPostsUseCase
import com.neup.domain.feature.post.usecase.RemoveBookmarkUseCase
import com.neup.domain.feature.post.usecase.ReportCommentUseCase
import com.neup.domain.feature.post.usecase.ReportPostUseCase
import com.neup.domain.feature.post.usecase.SendThanksUseCase
import com.neup.presentation.LoginGuide
import com.neup.presentation.LoginSession
import com.neup.presentation.RestrictionGuide
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.RelatedPostSource
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.link.Contact
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.link.TextCopier
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.PostSharer
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.PostErrorCode
import com.neup.presentation.ui.feed.model.PostShareResult
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailData
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiEvent
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.toUiModel
import com.neup.presentation.ui.feed.postdetail.model.withHighlightedComment
import com.neup.presentation.ui.model.loadedValue
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

private const val SUBMITTING_COMMENT_ID = 0L

class PostDetailViewModel(
    private val highlightedCommentId: Long?,
    savedStateHandle: SavedStateHandle,
    private val getPostDetailUseCase: GetPostDetailUseCase,
    private val getRelatedPostsUseCase: GetRelatedPostsUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val getCommentUseCase: GetCommentUseCase,
    private val sendThanksUseCase: SendThanksUseCase,
    private val cancelThanksUseCase: CancelThanksUseCase,
    private val addBookmarkUseCase: AddBookmarkUseCase,
    private val removeBookmarkUseCase: RemoveBookmarkUseCase,
    private val createCommentUseCase: CreateCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val reportPostUseCase: ReportPostUseCase,
    private val reportCommentUseCase: ReportCommentUseCase,
    private val loginSession: LoginSession,
    private val loginGuide: LoginGuide,
    private val restrictionGuide: RestrictionGuide,
    private val postChangeBus: PostChangeBus,
    private val linkOpener: LinkOpener,
    private val postSharer: PostSharer,
    private val textCopier: TextCopier
) : ViewModel() {
    private val postId = savedStateHandle.toRoute<AppRoute.PostDetail>().postId

    private val _uiState = MutableStateFlow(PostDetailUiState())
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PostDetailUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PostDetailUiEvent> = _uiEvent.receiveAsFlow()

    val commentFieldState = TextFieldState()
    val reportDetailFieldState = TextFieldState()

    init {
        observeThanks()
        observeCommentInput()
        observeLoginState()
        observeLoginGuide()
        observeRestrictionNotice()
        observePostChange()
        fetchPostDetail()
    }

    fun onAction(action: PostDetailUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PostDetailUiState, action: PostDetailUiAction) {
        when (action) {
            is PostDetailUiAction.StateOnly -> Unit

            PostDetailUiAction.BackClick -> sendEvent(PostDetailUiEvent.NavigateBack)

            PostDetailUiAction.ContactCopyClick -> copyContact()

            PostDetailUiAction.PostReportClick -> prepareReport(state)

            is PostDetailUiAction.GuideToggle -> trackGuideOpen(state, action.guideOrder)

            is PostDetailUiAction.GuideLinkClick -> {
                linkOpener.open(action.url)
                trackGuideOpen(state, action.guideOrder)
            }

            PostDetailUiAction.ThanksClick -> sendThanks(state)

            PostDetailUiAction.ThanksCancelClick -> cancelThanks(state)

            PostDetailUiAction.ShareClick -> sharePost(state)

            PostDetailUiAction.BookmarkClick -> addBookmark(state)

            PostDetailUiAction.BookmarkCancelClick -> removeBookmark(state)

            PostDetailUiAction.EditClick -> sendEvent(PostDetailUiEvent.NavigateToPostEdit(postId))

            is PostDetailUiAction.RelatedPostClick -> {
                val event = AnalyticsEvent.RelatedPostClick(
                    postId = action.postId,
                    source = RelatedPostSource.POST_DETAIL
                )
                trackEvent(event)
                sendEvent(PostDetailUiEvent.NavigateToPostDetail(action.postId))
            }

            PostDetailUiAction.RelatedPostsViewAllClick -> {
                sendEvent(PostDetailUiEvent.NavigateToRelatedPosts(postId))
            }

            PostDetailUiAction.DisabledCommentInputClick -> loginGuide.show()

            PostDetailUiAction.CommentSubmitClick -> createComment(state)

            is PostDetailUiAction.CommentReportClick -> prepareReport(state)

            PostDetailUiAction.CommentsEndReach -> fetchNextCommentsAtEnd(state)

            PostDetailUiAction.CommentsLoadMoreClick -> fetchNextComments(state)

            PostDetailUiAction.FeedClick -> sendEvent(PostDetailUiEvent.NavigateToFeed)

            PostDetailUiAction.PostReportConfirm -> reportPost(state)

            PostDetailUiAction.PostDeleteConfirm -> deletePost(state)

            PostDetailUiAction.CommentDeleteConfirm -> deleteComment(state)

            PostDetailUiAction.CommentReportConfirm -> reportComment(state)
        }
    }

    private fun sendEvent(event: PostDetailUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeThanks() {
        viewModelScope.launch {
            _uiState
                .mapNotNull { state -> state.loadState.loadedValue?.post }
                .map { post ->
                    PostChange.ThanksChanged(
                        postId = post.id,
                        thanksCount = post.thanksCount,
                        isThanked = post.isThanked
                    )
                }
                .distinctUntilChanged()
                .collect { change -> postChangeBus.send(change) }
        }
    }

    private fun observeCommentInput() {
        viewModelScope.launch {
            snapshotFlow { commentFieldState.text.isNotBlank() }
                .collect { isFilled ->
                    val mutation = PostDetailMutation.CommentInputEdited(isFilled)
                    _uiState.update { reduce(it, mutation) }
                }
        }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, PostDetailMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun observeLoginGuide() {
        viewModelScope.launch {
            loginGuide.isVisible.collect { isVisible ->
                _uiState.update { reduce(it, PostDetailMutation.LoginGuideChanged(isVisible)) }
            }
        }
    }

    private fun observeRestrictionNotice() {
        viewModelScope.launch {
            restrictionGuide.notice.collect { notice ->
                val isVisible = notice != null
                _uiState.update {
                    reduce(it, PostDetailMutation.RestrictionNoticeChanged(isVisible))
                }
            }
        }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> {
                        val previousPost = _uiState.value.loadState.loadedValue?.post
                        val mutation = PostDetailMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }

                        val isPostUpdated = previousPost?.id == change.post.id
                        if (isPostUpdated && previousPost.hooks != change.post.hooks) {
                            fetchRelatedPosts()
                        }
                    }

                    is PostChange.Deleted -> Unit

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchPostDetail() {
        viewModelScope.launch {
            val postDetailDeferred = async { getPostDetailUseCase(postId) }
            val relatedPostsDeferred = async {
                getRelatedPostsUseCase(postId = postId, size = PostDetailUiState.RELATED_POST_COUNT)
            }
            val commentsDeferred = async { getCommentsUseCase(postId) }
            val highlightedCommentDeferred = async { loadHighlightedComment() }
            val postDetailResult = postDetailDeferred.await()
            val relatedPostsResult = relatedPostsDeferred.await()
            val commentsResult = commentsDeferred.await()
            val highlightedCommentResult = highlightedCommentDeferred.await()

            if (
                postDetailResult.isFailure ||
                relatedPostsResult.isFailure ||
                commentsResult.isFailure ||
                highlightedCommentResult.isFailure
            ) {
                _uiState.update { reduce(it, PostDetailMutation.PostDetailLoadFailed) }
                sendEvent(PostDetailUiEvent.ShowLoadFailedSnackbar)
                return@launch
            }

            val postDetail = postDetailResult.getOrNull()
            val relatedPosts = relatedPostsResult.getOrNull()
            val comments = commentsResult.getOrNull()
            if (postDetail == null || relatedPosts == null || comments == null) {
                _uiState.update { reduce(it, PostDetailMutation.PostDetailNotFound) }
                return@launch
            }

            val highlightedComment = highlightedCommentResult.getOrNull()?.toUiModel()
            val loadedData = PostDetailData(
                post = postDetail.toUiModel(),
                relatedPosts = relatedPosts.toUiModel(),
                comments = comments.toUiModel()
            )
            val data = if (highlightedComment == null) {
                loadedData
            } else {
                loadedData.withHighlightedComment(highlightedComment)
            }
            trackPostOpen(data.post)
            _uiState.update { reduce(it, PostDetailMutation.PostDetailLoaded(data)) }
            if (highlightedCommentId != null && highlightedComment == null) {
                sendEvent(PostDetailUiEvent.ShowHighlightedCommentUnavailableSnackbar)
            }
        }
    }

    private suspend fun loadHighlightedComment(): Result<PostCommentBoard?> =
        if (highlightedCommentId == null) {
            Result.success(null)
        } else {
            getCommentUseCase(postId = postId, commentId = highlightedCommentId)
        }

    private fun fetchRelatedPosts() {
        viewModelScope.launch {
            val relatedPosts = getRelatedPostsUseCase(
                postId = postId,
                size = PostDetailUiState.RELATED_POST_COUNT
            ).getOrNull()

            if (relatedPosts == null) {
                sendEvent(PostDetailUiEvent.ShowLoadFailedSnackbar)
                return@launch
            }

            val mutation = PostDetailMutation.RelatedPostsLoaded(relatedPosts.toUiModel())
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun fetchNextCommentsAtEnd(state: PostDetailUiState) {
        if (!state.isCommentsEndReachEnabled) return

        fetchNextComments(state)
    }

    private fun fetchNextComments(state: PostDetailUiState) {
        if (!state.isCommentsLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.comments?.nextCursor ?: return

        viewModelScope.launch {
            getCommentsUseCase(postId, cursor)
                .onSuccess { comments ->
                    val mutation = if (comments == null) {
                        PostDetailMutation.PostDetailNotFound
                    } else {
                        PostDetailMutation.NextCommentsLoaded(comments.toUiModel())
                    }
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PostDetailMutation.NextCommentsLoadFailed) }
                    sendEvent(PostDetailUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun trackPostOpen(post: PostDetailUiModel) {
        val event = AnalyticsEvent.PostOpen(
            postId = post.id,
            category = post.category,
            isMine = post.isMine
        )
        trackEvent(event)
    }

    private fun showLoginGuideIfLoggedOut(state: PostDetailUiState): Boolean {
        val isLoginRequired = state.loginState.isLoginRequired
        if (isLoginRequired) loginGuide.show()

        return isLoginRequired
    }

    private fun copyContact() {
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val event = if (textCopier.copy(Contact.EMAIL)) {
                PostDetailUiEvent.ShowContactCopiedSnackbar
            } else {
                PostDetailUiEvent.ShowContactCopyFailedSnackbar
            }
            sendEvent(event)
        }
    }

    private fun prepareReport(state: PostDetailUiState) {
        if (showLoginGuideIfLoggedOut(state)) return

        reportDetailFieldState.clearText()
    }

    private fun trackGuideOpen(state: PostDetailUiState, guideOrder: Int) {
        if (guideOrder in state.expandedGuideOrders) return

        val post = state.loadState.loadedValue?.post ?: return
        val guide = post.guides.find { guide -> guide.order == guideOrder } ?: return
        val event = AnalyticsEvent.GuideOpen(
            postId = post.id,
            order = guide.order,
            format = guide.format
        )
        trackEvent(event)
    }

    private fun sendThanks(state: PostDetailUiState) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isThanksRequestEnabled) return

        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch {
            sendThanksUseCase(postId)
                .onSuccess { thanks ->
                    trackEvent(AnalyticsEvent.ThanksSend(postId, post.category))
                    handleThanksSuccess(
                        post = post,
                        thanksCount = thanks.thanksCount,
                        isThanked = thanks.isThanked
                    )
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowActionFailedSnackbar)
                }
        }
    }

    private fun cancelThanks(state: PostDetailUiState) {
        if (!state.isThanksRequestEnabled) return

        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch {
            cancelThanksUseCase(postId)
                .onSuccess { thanks ->
                    handleThanksSuccess(
                        post = post,
                        thanksCount = thanks.thanksCount,
                        isThanked = thanks.isThanked
                    )
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowActionFailedSnackbar)
                }
        }
    }

    private suspend fun handleThanksSuccess(
        post: PostDetailUiModel,
        thanksCount: Int,
        isThanked: Boolean
    ) {
        val mutation = PostDetailMutation.ThanksChanged(
            thanksCount = thanksCount,
            isThanked = isThanked
        )
        val updatedPost = post.copy(thanksCount = thanksCount, isThanked = isThanked)
        _uiState.update { reduce(it, mutation) }
        postChangeBus.send(PostChange.ThanksToggled(updatedPost))
    }

    private fun sharePost(state: PostDetailUiState) {
        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            when (postSharer.share(postId = postId, subjectName = post.subjectName)) {
                PostShareResult.SHARED -> {
                    trackEvent(AnalyticsEvent.PostShare(postId, post.category))
                }

                PostShareResult.LINK_COPIED -> {
                    trackEvent(AnalyticsEvent.PostShare(postId, post.category))
                    sendEvent(PostDetailUiEvent.ShowLinkCopiedSnackbar)
                }

                PostShareResult.CANCELED -> Unit

                PostShareResult.FAILED -> sendEvent(PostDetailUiEvent.ShowShareFailedSnackbar)
            }
        }
    }

    private fun addBookmark(state: PostDetailUiState) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isBookmarkRequestEnabled) return

        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch {
            addBookmarkUseCase(postId)
                .onSuccess { bookmark ->
                    handleBookmarkSuccess(post, bookmark.isBookmarked)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowBookmarkFailedSnackbar)
                }
        }
    }

    private fun removeBookmark(state: PostDetailUiState) {
        if (!state.isBookmarkRequestEnabled) return

        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch {
            removeBookmarkUseCase(postId)
                .onSuccess { bookmark ->
                    handleBookmarkSuccess(post, bookmark.isBookmarked)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowBookmarkFailedSnackbar)
                }
        }
    }

    private suspend fun handleBookmarkSuccess(post: PostDetailUiModel, isBookmarked: Boolean) {
        val mutation = PostDetailMutation.BookmarkChanged(isBookmarked)
        val updatedPost = post.copy(isBookmarked = isBookmarked)
        _uiState.update { reduce(it, mutation) }
        postChangeBus.send(PostChange.BookmarkChanged(updatedPost))
    }

    private fun createComment(state: PostDetailUiState) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isCommentSubmitEnabled) return

        val post = state.loadState.loadedValue?.post ?: return
        val loggedInState = state.loginState as? LoginState.LoggedIn
        val content = commentFieldState.text.toString().trim()
        val comment = PostCommentCreateBoard(content = content)
        val submittingComment = PostCommentUiModel(
            id = SUBMITTING_COMMENT_ID,
            authorNickname = loggedInState?.nickname ?: "",
            content = content,
            isPostAuthor = post.isMine,
            hasSentThanks = post.isThanked,
            isMine = true,
            createdAt = Clock.System.now()
        )
        _uiState.update { reduce(it, PostDetailMutation.CommentSubmitStarted(submittingComment)) }
        commentFieldState.clearText()

        viewModelScope.launch {
            createCommentUseCase(postId, comment)
                .onSuccess { createdComment ->
                    val createdCommentUiModel = createdComment.toUiModel()
                    val mutation = PostDetailMutation.CommentCreated(createdCommentUiModel)
                    _uiState.update { reduce(it, mutation) }
                    postChangeBus.send(PostChange.MyCommentCreated(post, createdCommentUiModel))
                }
                .onFailure { exception ->
                    restoreComment(content)
                    handleRequestFailure(
                        exception = exception,
                        failedEvent = PostDetailUiEvent.ShowCommentSubmitFailedSnackbar
                    )
                }
        }
    }

    private fun restoreComment(content: String) {
        val restoredText = restoreCommentInput(
            submittedText = content,
            currentText = commentFieldState.text.toString()
        )
        commentFieldState.setTextAndPlaceCursorAtEnd(restoredText)
    }

    private fun restoreCommentInput(submittedText: String, currentText: String): String =
        if (currentText.isBlank()) {
            submittedText
        } else {
            "$submittedText\n$currentText".take(PostDetailUiState.COMMENT_MAX_LENGTH)
        }

    private fun reportPost(state: PostDetailUiState) {
        if (!state.isReportSubmitEnabled) return

        val report = createReport(state) ?: return

        viewModelScope.launch {
            reportPostUseCase(postId, report)
                .onSuccess {
                    handleReportSuccess(PostDetailMutation.PostReported)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowReportFailedSnackbar)
                }
        }
    }

    private fun createReport(state: PostDetailUiState): PostReportCreateBoard? {
        val reason = state.selectedReportReason ?: return null
        val detail = reportDetailFieldState.text.toString().trim()

        return PostReportCreateBoard(
            reason = reason.name,
            detail = detail.ifEmpty { null }
        )
    }

    private fun handleReportSuccess(mutation: PostDetailMutation) {
        _uiState.update { reduce(it, mutation) }
        sendEvent(PostDetailUiEvent.ShowReportedSnackbar)
    }

    private fun deletePost(state: PostDetailUiState) {
        if (!state.isPostDeleteRequestEnabled) return

        val post = state.loadState.loadedValue?.post ?: return

        viewModelScope.launch {
            deletePostUseCase(postId)
                .onSuccess {
                    postChangeBus.send(PostChange.Deleted(postId, post.thanksCount))
                    sendEvent(PostDetailUiEvent.ShowPostDeletedSnackbar)
                    sendEvent(PostDetailUiEvent.NavigateBack)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, PostDetailUiEvent.ShowPostDeleteFailedSnackbar)
                }
        }
    }

    private fun deleteComment(state: PostDetailUiState) {
        if (!state.isCommentDeleteRequestEnabled) return

        val commentId = state.deleteTargetCommentId ?: return
        val comments = state.loadState.loadedValue?.comments?.items ?: return
        val isMyComment = comments.any { comment -> comment.id == commentId && comment.isMine }

        viewModelScope.launch {
            deleteCommentUseCase(postId = postId, commentId = commentId)
                .onSuccess {
                    _uiState.update { reduce(it, PostDetailMutation.CommentDeleted(commentId)) }
                    if (isMyComment) postChangeBus.send(PostChange.MyCommentDeleted(commentId))
                }
                .onFailure { exception ->
                    handleRequestFailure(
                        exception = exception,
                        failedEvent = PostDetailUiEvent.ShowCommentDeleteFailedSnackbar,
                        commentId = commentId
                    )
                }
        }
    }

    private fun reportComment(state: PostDetailUiState) {
        if (!state.isReportSubmitEnabled) return

        val commentId = state.reportTargetCommentId ?: return
        val report = createReport(state) ?: return

        viewModelScope.launch {
            reportCommentUseCase(
                postId = postId,
                commentId = commentId,
                report = report
            )
                .onSuccess {
                    handleReportSuccess(PostDetailMutation.CommentReported(commentId))
                }
                .onFailure { exception ->
                    handleRequestFailure(
                        exception = exception,
                        failedEvent = PostDetailUiEvent.ShowReportFailedSnackbar,
                        commentId = commentId
                    )
                }
        }
    }

    private fun handleRequestFailure(
        exception: Throwable,
        failedEvent: PostDetailUiEvent,
        commentId: Long? = null
    ) {
        val code = (exception as? ApiErrorException)?.code
        if (code == PostErrorCode.POST_NOT_FOUND) {
            _uiState.update { reduce(it, PostDetailMutation.PostDetailNotFound) }
            return
        }
        if (code == PostErrorCode.COMMENT_NOT_FOUND && commentId != null) {
            _uiState.update { reduce(it, PostDetailMutation.CommentDeleted(commentId)) }
            sendEvent(PostDetailUiEvent.ShowCommentNotFoundSnackbar)
            return
        }

        _uiState.update { reduce(it, PostDetailMutation.RequestFailed) }
        when (code) {
            PostErrorCode.UNAUTHORIZED,
            PostErrorCode.INVALID_REFRESH_TOKEN -> loginGuide.show()

            PostErrorCode.ACCOUNT_SUSPENDED -> Unit

            PostErrorCode.WRITE_SUSPENDED -> restrictionGuide.requestWriteSuspension()

            PostErrorCode.CONTENT_NOT_ALLOWED -> {
                restrictionGuide.show(RestrictionNotice(RestrictionType.CONTENT_NOT_ALLOWED))
            }

            PostErrorCode.TOO_MANY_REQUESTS -> sendEvent(PostDetailUiEvent.ShowTooManyRequestsSnackbar)

            PostErrorCode.DAILY_LIMIT_EXCEEDED -> {
                restrictionGuide.show(RestrictionNotice(RestrictionType.COMMENT_DAILY_LIMIT))
            }

            else -> sendEvent(failedEvent)
        }
    }
}