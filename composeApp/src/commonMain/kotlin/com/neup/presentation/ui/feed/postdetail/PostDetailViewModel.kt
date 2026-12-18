package com.neup.presentation.ui.feed.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiEvent
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getPostDetailUseCase: GetPostDetailUseCase
) : ViewModel() {
    private val postId = savedStateHandle.toRoute<AppRoute.PostDetail>().postId

    private val _uiState = MutableStateFlow(PostDetailUiState())
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PostDetailUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PostDetailUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPostDetail()
    }

    fun onAction(action: PostDetailUiAction) {
        when (action) {
            PostDetailUiAction.BackClick -> sendEvent(PostDetailUiEvent.NavigateBack)

            PostDetailUiAction.FeedClick -> sendEvent(PostDetailUiEvent.NavigateToFeed)
        }
    }

    private fun sendEvent(event: PostDetailUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchPostDetail() {
        viewModelScope.launch {
            getPostDetailUseCase(postId)
                .onSuccess { postDetail ->
                    val mutation = if (postDetail == null) {
                        PostDetailMutation.PostDetailNotFound
                    } else {
                        PostDetailMutation.PostDetailLoaded(postDetail.toUiModel())
                    }
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PostDetailMutation.PostDetailLoadFailed) }
                    sendEvent(PostDetailUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}