package com.neup.presentation.ui.mypage.mycomments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.usecase.DeleteCommentUseCase
import com.neup.domain.feature.post.usecase.GetMyCommentsUseCase
import com.neup.presentation.LoginGuide
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.PostErrorCode
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentUiModel
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsMutation
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiAction
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiEvent
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiState
import com.neup.presentation.ui.mypage.mycomments.model.toMyCommentUiModel
import com.neup.presentation.ui.mypage.mycomments.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyCommentsViewModel(
    private val getMyCommentsUseCase: GetMyCommentsUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val loginGuide: LoginGuide,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyCommentsUiState())
    val uiState: StateFlow<MyCommentsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyCommentsUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyCommentsUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchMyComments()
    }

    fun onAction(action: MyCommentsUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyCommentsUiState, action: MyCommentsUiAction) {
        when (action) {
            is MyCommentsUiAction.StateOnly -> Unit

            MyCommentsUiAction.BackClick -> sendEvent(MyCommentsUiEvent.NavigateBack)

            is MyCommentsUiAction.CommentClick -> sendEvent(postDetailEvent(action.comment))

            MyCommentsUiAction.EndReach -> fetchNextMyCommentsAtEnd(state)

            MyCommentsUiAction.LoadMoreClick -> fetchNextMyComments(state)

            MyCommentsUiAction.CommentDeleteConfirm -> deleteComment(state)
        }
    }

    private fun sendEvent(event: MyCommentsUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> {
                        val mutation = MyCommentsMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = MyCommentsMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.MyCommentCreated -> {
                        val comment = change.comment.toMyCommentUiModel(change.post)
                        val mutation = MyCommentsMutation.MyCommentCreated(comment)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.MyCommentDeleted -> {
                        val mutation = MyCommentsMutation.MyCommentDeleted(change.commentId)
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
    }

    private fun fetchMyComments() {
        viewModelScope.launch {
            getMyCommentsUseCase()
                .onSuccess { comments ->
                    val commentsUiModel = comments.toUiModel()
                    val mutation = MyCommentsMutation.MyCommentsLoaded(commentsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyCommentsMutation.MyCommentsLoadFailed) }
                    sendEvent(MyCommentsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun postDetailEvent(comment: MyCommentUiModel): MyCommentsUiEvent =
        if (comment.isHidden) {
            MyCommentsUiEvent.NavigateToPostDetail(comment.postId)
        } else {
            MyCommentsUiEvent.NavigateToCommentPostDetail(
                postId = comment.postId,
                commentId = comment.id
            )
        }

    private fun fetchNextMyCommentsAtEnd(state: MyCommentsUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextMyComments(state)
    }

    private fun fetchNextMyComments(state: MyCommentsUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getMyCommentsUseCase(cursor)
                .onSuccess { comments ->
                    val commentsUiModel = comments.toUiModel()
                    val mutation = MyCommentsMutation.NextMyCommentsLoaded(commentsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyCommentsMutation.NextMyCommentsLoadFailed) }
                    sendEvent(MyCommentsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun deleteComment(state: MyCommentsUiState) {
        if (!state.isCommentDeleteRequestEnabled) return

        val comment = state.deleteTargetComment ?: return

        viewModelScope.launch {
            deleteCommentUseCase(postId = comment.postId, commentId = comment.id)
                .onSuccess {
                    _uiState.update { reduce(it, MyCommentsMutation.CommentDeleted(comment.id)) }
                    postChangeBus.send(PostChange.MyCommentDeleted(comment.id))
                }
                .onFailure { exception ->
                    handleDeleteFailure(exception, comment.id)
                }
        }
    }

    private fun handleDeleteFailure(exception: Throwable, commentId: Long) {
        val code = (exception as? ApiErrorException)?.code
        if (code == PostErrorCode.COMMENT_NOT_FOUND) {
            _uiState.update { reduce(it, MyCommentsMutation.CommentDeleted(commentId)) }
            sendEvent(MyCommentsUiEvent.ShowCommentNotFoundSnackbar)
            return
        }

        _uiState.update { reduce(it, MyCommentsMutation.RequestFailed) }
        when (code) {
            PostErrorCode.UNAUTHORIZED,
            PostErrorCode.INVALID_REFRESH_TOKEN -> loginGuide.show()

            PostErrorCode.ACCOUNT_SUSPENDED -> Unit

            PostErrorCode.POST_NOT_FOUND -> {
                sendEvent(MyCommentsUiEvent.ShowCommentNotDeletableSnackbar)
            }

            PostErrorCode.TOO_MANY_REQUESTS -> {
                sendEvent(MyCommentsUiEvent.ShowTooManyRequestsSnackbar)
            }

            else -> sendEvent(MyCommentsUiEvent.ShowCommentDeleteFailedSnackbar)
        }
    }
}