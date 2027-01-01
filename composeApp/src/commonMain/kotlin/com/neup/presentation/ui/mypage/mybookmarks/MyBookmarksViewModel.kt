package com.neup.presentation.ui.mypage.mybookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetBookmarkedPostsUseCase
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.toMyBookmarksUiModel
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksMutation
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiAction
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiEvent
import com.neup.presentation.ui.mypage.mybookmarks.model.MyBookmarksUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyBookmarksViewModel(
    private val getBookmarkedPostsUseCase: GetBookmarkedPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyBookmarksUiState())
    val uiState: StateFlow<MyBookmarksUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyBookmarksUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyBookmarksUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchMyBookmarks()
    }

    fun onAction(action: MyBookmarksUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyBookmarksUiState, action: MyBookmarksUiAction) {
        when (action) {
            MyBookmarksUiAction.BackClick -> sendEvent(MyBookmarksUiEvent.NavigateBack)

            is MyBookmarksUiAction.PostClick -> {
                sendEvent(MyBookmarksUiEvent.NavigateToPostDetail(action.postId))
            }

            MyBookmarksUiAction.EndReach -> fetchNextMyBookmarksAtEnd(state)

            MyBookmarksUiAction.LoadMoreClick -> fetchNextMyBookmarks(state)
        }
    }

    private fun sendEvent(event: MyBookmarksUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> {
                        val mutation = MyBookmarksMutation.BookmarkChanged(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Updated -> Unit

                    is PostChange.Deleted -> Unit

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchMyBookmarks() {
        viewModelScope.launch {
            getBookmarkedPostsUseCase()
                .onSuccess { bookmarks ->
                    val bookmarksUiModel = bookmarks.toMyBookmarksUiModel()
                    val mutation = MyBookmarksMutation.MyBookmarksLoaded(bookmarksUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyBookmarksMutation.MyBookmarksLoadFailed) }
                    sendEvent(MyBookmarksUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchNextMyBookmarksAtEnd(state: MyBookmarksUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextMyBookmarks(state)
    }

    private fun fetchNextMyBookmarks(state: MyBookmarksUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            getBookmarkedPostsUseCase(cursor)
                .onSuccess { bookmarks ->
                    val bookmarksUiModel = bookmarks.toMyBookmarksUiModel()
                    val mutation = MyBookmarksMutation.NextMyBookmarksLoaded(bookmarksUiModel)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyBookmarksMutation.NextMyBookmarksLoadFailed) }
                    sendEvent(MyBookmarksUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}