package com.neup.presentation.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedViewModel(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<FeedUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<FeedUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPosts()
    }

    private fun sendEvent(event: FeedUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchPosts() {
        viewModelScope.launch {
            getPostsUseCase()
                .onSuccess { posts ->
                    val postUiModels = posts.map { it.toUiModel() }
                    _uiState.update { reduce(it, FeedMutation.PostsLoaded(postUiModels)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, FeedMutation.PostsLoadFailed) }
                    sendEvent(FeedUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}