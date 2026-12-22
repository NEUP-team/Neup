package com.neup.presentation.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.toUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedViewModel(
    private val getPostsUseCase: GetPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<FeedUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<FeedUiEvent> = _uiEvent.receiveAsFlow()

    private var fetchPostsJob: Job? = null

    init {
        observePostChange()
        fetchPosts()
    }

    fun onAction(action: FeedUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: FeedUiState, action: FeedUiAction) {
        when (action) {
            is FeedUiAction.CategoryClick -> fetchPosts()

            is FeedUiAction.HookClick -> fetchPosts()

            FeedUiAction.ClearFiltersClick -> fetchPosts()

            is FeedUiAction.PostClick -> sendEvent(FeedUiEvent.NavigateToPostDetail(action.postId))
        }
    }

    private fun sendEvent(event: FeedUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> {
                        val mutation = FeedMutation.PostThanksChanged(
                            postId = change.postId,
                            thanksCount = change.thanksCount
                        )
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> {
                        val mutation = FeedMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = FeedMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
    }

    private fun fetchPosts() {
        val state = _uiState.value
        val category = state.selectedCategory?.name
        val hook = state.selectedHook?.name

        fetchPostsJob?.cancel()
        fetchPostsJob = viewModelScope.launch {
            getPostsUseCase(category, hook)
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