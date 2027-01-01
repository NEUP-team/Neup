package com.neup.presentation.ui.mypage.mythanks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetThankedPostsUseCase
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksMutation
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiAction
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiEvent
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyThanksViewModel(
    private val getThankedPostsUseCase: GetThankedPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyThanksUiState())
    val uiState: StateFlow<MyThanksUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyThanksUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyThanksUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchMyThanks()
    }

    fun onAction(action: MyThanksUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyThanksUiState, action: MyThanksUiAction) {
        when (action) {
            MyThanksUiAction.BackClick -> sendEvent(MyThanksUiEvent.NavigateBack)

            is MyThanksUiAction.PostClick -> {
                sendEvent(MyThanksUiEvent.NavigateToPostDetail(action.postId))
            }

            MyThanksUiAction.EndReach -> fetchNextMyThanksAtEnd(state)

            MyThanksUiAction.LoadMoreClick -> fetchNextMyThanks(state)
        }
    }

    private fun sendEvent(event: MyThanksUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> {
                        val mutation = MyThanksMutation.ThanksToggled(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> Unit

                    is PostChange.Deleted -> Unit

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchMyThanks() {
        viewModelScope.launch {
            getThankedPostsUseCase()
                .onSuccess { posts ->
                    val postsUiModel = posts.toUiModel()
                    val mutation = MyThanksMutation.MyThanksLoaded(postsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyThanksMutation.MyThanksLoadFailed) }
                    sendEvent(MyThanksUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchNextMyThanksAtEnd(state: MyThanksUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextMyThanks(state)
    }

    private fun fetchNextMyThanks(state: MyThanksUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getThankedPostsUseCase(cursor)
                .onSuccess { posts ->
                    val postsUiModel = posts.toUiModel()
                    val mutation = MyThanksMutation.NextMyThanksLoaded(postsUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyThanksMutation.NextMyThanksLoadFailed) }
                    sendEvent(MyThanksUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}