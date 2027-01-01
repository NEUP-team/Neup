package com.neup.presentation.ui.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.PostErrorCode
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.search.model.SearchMutation
import com.neup.presentation.ui.search.model.SearchUiAction
import com.neup.presentation.ui.search.model.SearchUiEvent
import com.neup.presentation.ui.search.model.SearchUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val getPostsUseCase: GetPostsUseCase,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SearchUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SearchUiEvent> = _uiEvent.receiveAsFlow()

    val keywordFieldState = TextFieldState()
    val pageInputFieldState = TextFieldState()

    private var fetchPostsJob: Job? = null

    init {
        observeKeywordInput()
        observePostChange()
    }

    fun onAction(action: SearchUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: SearchUiState, action: SearchUiAction) {
        when (action) {
            is SearchUiAction.StateOnly -> Unit

            SearchUiAction.SearchClick -> searchPosts(state)

            is SearchUiAction.PostClick -> {
                sendEvent(SearchUiEvent.NavigateToPostDetail(action.postId))
            }

            is SearchUiAction.PageClick -> movePage(state, action.page)

            SearchUiAction.PageInputSubmit -> submitPageInput(state)

            SearchUiAction.PageInputDismiss -> pageInputFieldState.clearText()
        }
    }

    private fun sendEvent(event: SearchUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeKeywordInput() {
        viewModelScope.launch {
            snapshotFlow { keywordFieldState.text.isNotBlank() }
                .collect { isFilled ->
                    _uiState.update { reduce(it, SearchMutation.KeywordInputEdited(isFilled)) }
                }
        }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.ThanksToggled -> Unit

                    is PostChange.BookmarkChanged -> Unit

                    is PostChange.Updated -> {
                        val mutation = SearchMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = SearchMutation.PostDeleted(change.postId)
                        _uiState.update { reduce(it, mutation) }
                        refillEmptyPage()
                    }

                    is PostChange.MyCommentCreated -> Unit

                    is PostChange.MyCommentDeleted -> Unit
                }
            }
        }
    }

    private fun fetchPosts(keyword: String) {
        fetchPostsJob?.cancel()
        fetchPostsJob = viewModelScope.launch {
            getPostsUseCase(category = null, hooks = emptyList(), keyword = keyword)
                .onSuccess { postPage ->
                    trackEvent(AnalyticsEvent.PostSearch(resultCount = postPage.totalCount))
                    val mutation = SearchMutation.PostsLoaded(postPage.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, SearchMutation.PostsLoadFailed) }
                    sendEvent(loadFailedEvent(exception))
                }
        }
    }

    private fun fetchPage(page: Int) {
        val keyword = _uiState.value.searchedKeyword ?: return

        fetchPostsJob?.cancel()
        fetchPostsJob = viewModelScope.launch {
            getPostsUseCase(category = null, hooks = emptyList(), keyword = keyword, page = page)
                .onSuccess { postPage ->
                    if (postPage.items.isEmpty() && postPage.totalPages > 0) {
                        fetchPage(postPage.totalPages)
                        return@launch
                    }
                    val mutation = SearchMutation.PostsLoaded(postPage.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, SearchMutation.PageLoadFailed) }
                    sendEvent(loadFailedEvent(exception))
                }
        }
    }

    private fun loadFailedEvent(exception: Throwable): SearchUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            PostErrorCode.TOO_MANY_REQUESTS -> SearchUiEvent.ShowTooManyRequestsSnackbar
            else -> SearchUiEvent.ShowLoadFailedSnackbar
        }

    private fun searchPosts(state: SearchUiState) {
        if (!state.isKeywordInputFilled) return

        val keyword = keywordFieldState.text.trim().toString()
        _uiState.update { reduce(it, SearchMutation.SearchStarted(keyword)) }
        sendEvent(SearchUiEvent.HideKeyboard)
        fetchPosts(keyword)
    }

    private fun movePage(state: SearchUiState, page: Int) {
        if (!state.isPageRequestEnabled) return

        fetchPage(page)
    }

    private fun submitPageInput(state: SearchUiState) {
        val totalPages = state.loadState.loadedValue?.totalPages ?: return
        val inputPage = pageInputFieldState.text.toString().toIntOrNull() ?: return

        pageInputFieldState.clearText()
        val targetPage = inputPage.coerceIn(minimumValue = 1, maximumValue = totalPages)
        onAction(SearchUiAction.PageClick(targetPage))
    }

    private fun refillEmptyPage() {
        val postPage = _uiState.value.loadState.loadedValue ?: return
        if (postPage.items.isNotEmpty() || postPage.totalCount == 0) return

        onAction(SearchUiAction.PageClick(postPage.page))
    }
}