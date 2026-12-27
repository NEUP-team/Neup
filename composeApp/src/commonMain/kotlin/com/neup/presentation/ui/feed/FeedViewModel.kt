package com.neup.presentation.ui.feed

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.loadedValue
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

    val pageInputFieldState = TextFieldState()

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
            is FeedUiAction.StateOnly -> Unit

            is FeedUiAction.CategoryClick -> {
                trackCategorySelect(state, action.category)
                fetchPosts()
            }

            is FeedUiAction.HookClick -> {
                trackHookSelect(state, action.hook)
                fetchPosts()
            }

            FeedUiAction.ClearFiltersClick -> fetchPosts()

            is FeedUiAction.PostClick -> sendEvent(FeedUiEvent.NavigateToPostDetail(action.postId))

            is FeedUiAction.PageClick -> movePage(state, action.page)

            FeedUiAction.PageInputSubmit -> submitPageInput(state)

            FeedUiAction.PageInputDismiss -> pageInputFieldState.clearText()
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
                        refillEmptyPage()
                    }

                    is PostChange.Deleted -> {
                        val mutation = FeedMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                        refillEmptyPage()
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
            getPostsUseCase(category = category, hook = hook)
                .onSuccess { postPage ->
                    _uiState.update { reduce(it, FeedMutation.PostsLoaded(postPage.toUiModel())) }
                }
                .onFailure {
                    _uiState.update { reduce(it, FeedMutation.PostsLoadFailed) }
                    sendEvent(FeedUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun fetchPage(page: Int) {
        val state = _uiState.value
        val category = state.selectedCategory?.name
        val hook = state.selectedHook?.name

        fetchPostsJob?.cancel()
        fetchPostsJob = viewModelScope.launch {
            getPostsUseCase(category = category, hook = hook, page = page)
                .onSuccess { postPage ->
                    if (postPage.items.isEmpty() && postPage.totalPages > 0) {
                        fetchPage(postPage.totalPages)
                        return@launch
                    }
                    _uiState.update { reduce(it, FeedMutation.PostsLoaded(postPage.toUiModel())) }
                }
                .onFailure {
                    _uiState.update { reduce(it, FeedMutation.PageLoadFailed) }
                    sendEvent(FeedUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }

    private fun trackCategorySelect(state: FeedUiState, category: PostCategory?) {
        if (category == null || category == state.selectedCategory) return

        trackEvent(AnalyticsEvent.FilterSelect(category = category))
    }

    private fun trackHookSelect(state: FeedUiState, hook: PostHook) {
        if (hook == state.selectedHook) return

        trackEvent(AnalyticsEvent.FilterSelect(hook = hook))
    }

    private fun movePage(state: FeedUiState, page: Int) {
        if (!state.isPageRequestEnabled) return

        fetchPage(page)
    }

    private fun submitPageInput(state: FeedUiState) {
        val totalPages = state.loadState.loadedValue?.totalPages ?: return
        val inputPage = pageInputFieldState.text.toString().toIntOrNull() ?: return

        pageInputFieldState.clearText()
        val targetPage = inputPage.coerceIn(minimumValue = 1, maximumValue = totalPages)
        onAction(FeedUiAction.PageClick(targetPage))
    }

    private fun refillEmptyPage() {
        val postPage = _uiState.value.loadState.loadedValue ?: return
        if (postPage.items.isNotEmpty() || postPage.totalCount == 0) return

        onAction(FeedUiAction.PageClick(postPage.page))
    }
}