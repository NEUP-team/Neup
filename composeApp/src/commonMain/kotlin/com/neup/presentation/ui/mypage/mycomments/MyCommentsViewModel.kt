package com.neup.presentation.ui.mypage.mycomments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetMyCommentsUseCase
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.model.loadedValue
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
            MyCommentsUiAction.BackClick -> sendEvent(MyCommentsUiEvent.NavigateBack)

            is MyCommentsUiAction.CommentClick -> {
                sendEvent(MyCommentsUiEvent.NavigateToPostDetail(action.postId))
            }

            MyCommentsUiAction.EndReach -> fetchNextMyCommentsAtEnd(state)

            MyCommentsUiAction.LoadMoreClick -> fetchNextMyComments(state)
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
}