package com.neup.presentation.ui.mypage.myposts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetMyPostsUseCase
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.toMyPostsUiModel
import com.neup.presentation.ui.mypage.myposts.model.MyPostsMutation
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiAction
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiEvent
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyPostsViewModel(
    private val getMyPostsUseCase: GetMyPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyPostsUiState())
    val uiState: StateFlow<MyPostsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyPostsUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyPostsUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchMyPosts()
    }

    fun onAction(action: MyPostsUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyPostsUiState, action: MyPostsUiAction) {
        when (action) {
            MyPostsUiAction.BackClick -> sendEvent(MyPostsUiEvent.NavigateBack)

            is MyPostsUiAction.PostClick -> {
                sendEvent(MyPostsUiEvent.NavigateToPostDetail(action.postId))
            }

            MyPostsUiAction.EndReach -> fetchNextMyPostsAtEnd(state)

            MyPostsUiAction.LoadMoreClick -> fetchNextMyPosts(state)
        }
    }

    private fun sendEvent(event: MyPostsUiEvent) {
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
                        val mutation = MyPostsMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = MyPostsMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchMyPosts() {
        viewModelScope.launch {
            getMyPostsUseCase()
                .onSuccess { posts ->
                    val mutation = MyPostsMutation.MyPostsLoaded(posts.toMyPostsUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyPostsMutation.MyPostsLoadFailed) }
                    sendEvent(MyPostsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchNextMyPostsAtEnd(state: MyPostsUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextMyPosts(state)
    }

    private fun fetchNextMyPosts(state: MyPostsUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getMyPostsUseCase(cursor)
                .onSuccess { posts ->
                    val mutation = MyPostsMutation.NextMyPostsLoaded(posts.toMyPostsUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyPostsMutation.NextMyPostsLoadFailed) }
                    sendEvent(MyPostsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}