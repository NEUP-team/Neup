package com.neup.presentation.ui.feed.relatedposts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.neup.domain.feature.post.usecase.GetRelatedPostsUseCase
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.RelatedPostSource
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.navigation.AppRoute
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsMutation
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiAction
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiEvent
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiState
import com.neup.presentation.ui.model.loadedValue
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RelatedPostsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getRelatedPostsUseCase: GetRelatedPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val postId = savedStateHandle.toRoute<AppRoute.RelatedPosts>().postId

    private val _uiState = MutableStateFlow(RelatedPostsUiState())
    val uiState: StateFlow<RelatedPostsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<RelatedPostsUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<RelatedPostsUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePostChange()
        fetchRelatedPosts()
    }

    fun onAction(action: RelatedPostsUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: RelatedPostsUiState, action: RelatedPostsUiAction) {
        when (action) {
            RelatedPostsUiAction.BackClick -> {
                sendEvent(RelatedPostsUiEvent.NavigateBackToPostDetail(postId))
            }

            is RelatedPostsUiAction.PostClick -> {
                val event = AnalyticsEvent.RelatedPostClick(
                    postId = action.postId,
                    source = RelatedPostSource.RELATED_POSTS
                )
                trackEvent(event)
                sendEvent(RelatedPostsUiEvent.NavigateToPostDetail(action.postId))
            }

            RelatedPostsUiAction.FeedClick -> sendEvent(RelatedPostsUiEvent.NavigateToFeed)

            RelatedPostsUiAction.EndReach -> fetchNextRelatedPostsAtEnd(state)

            RelatedPostsUiAction.LoadMoreClick -> fetchNextRelatedPosts(state)
        }
    }

    private fun sendEvent(event: RelatedPostsUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> {
                        val mutation = RelatedPostsMutation.PostThanksChanged(
                            postId = change.postId,
                            thanksCount = change.thanksCount
                        )
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> Unit

                    is PostChange.Deleted -> Unit

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchRelatedPosts() {
        viewModelScope.launch {
            getRelatedPostsUseCase(postId)
                .onSuccess { relatedPosts ->
                    val mutation = if (relatedPosts == null) {
                        RelatedPostsMutation.RelatedPostsNotFound
                    } else {
                        RelatedPostsMutation.RelatedPostsLoaded(relatedPosts.toUiModel())
                    }
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, RelatedPostsMutation.RelatedPostsLoadFailed) }
                    sendEvent(RelatedPostsUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchNextRelatedPostsAtEnd(state: RelatedPostsUiState) {
        if (!state.isEndReachEnabled) return

        fetchNextRelatedPosts(state)
    }

    private fun fetchNextRelatedPosts(state: RelatedPostsUiState) {
        if (!state.isLoadMoreEnabled) return

        val cursor = state.loadState.loadedValue?.nextCursor ?: return

        viewModelScope.launch {
            val nextPosts = getRelatedPostsUseCase(postId, cursor).getOrNull()

            if (nextPosts == null) {
                _uiState.update { reduce(it, RelatedPostsMutation.NextRelatedPostsLoadFailed) }
                sendEvent(RelatedPostsUiEvent.ShowLoadFailedSnackbar)
                return@launch
            }

            val mutation = RelatedPostsMutation.NextRelatedPostsLoaded(nextPosts.toUiModel())
            _uiState.update { reduce(it, mutation) }
        }
    }
}