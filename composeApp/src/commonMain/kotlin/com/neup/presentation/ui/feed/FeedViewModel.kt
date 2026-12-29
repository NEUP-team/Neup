package com.neup.presentation.ui.feed

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.post.usecase.AddBookmarkUseCase
import com.neup.domain.feature.post.usecase.CancelThanksUseCase
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.domain.feature.post.usecase.RemoveBookmarkUseCase
import com.neup.domain.feature.post.usecase.SendThanksUseCase
import com.neup.domain.feature.welcome.usecase.CloseWelcomeUseCase
import com.neup.domain.feature.welcome.usecase.HideWelcomeTodayUseCase
import com.neup.domain.feature.welcome.usecase.IsWelcomeHiddenUseCase
import com.neup.presentation.LoginGuide
import com.neup.presentation.LoginSession
import com.neup.presentation.analytics.AnalyticsEvent
import com.neup.presentation.analytics.trackEvent
import com.neup.presentation.link.LinkOpener
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.component.NeupLegalLinksDefaults
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiEvent
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.PostErrorCode
import com.neup.presentation.ui.feed.model.PostShareResult
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.loadedValue
import kotlinx.coroutines.CoroutineStart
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
    private val sendThanksUseCase: SendThanksUseCase,
    private val cancelThanksUseCase: CancelThanksUseCase,
    private val addBookmarkUseCase: AddBookmarkUseCase,
    private val removeBookmarkUseCase: RemoveBookmarkUseCase,
    private val isWelcomeHiddenUseCase: IsWelcomeHiddenUseCase,
    private val closeWelcomeUseCase: CloseWelcomeUseCase,
    private val hideWelcomeTodayUseCase: HideWelcomeTodayUseCase,
    private val loginSession: LoginSession,
    private val loginGuide: LoginGuide,
    private val postChangeBus: PostChangeBus,
    private val linkOpener: LinkOpener,
    private val postSharer: PostSharer
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<FeedUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<FeedUiEvent> = _uiEvent.receiveAsFlow()

    val pageInputFieldState = TextFieldState()

    private var fetchPostsJob: Job? = null

    init {
        observeLoginState()
        observePostChange()
        fetchPosts()
        showWelcome()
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

            is FeedUiAction.ThanksClick -> sendThanks(state, action.postId)

            is FeedUiAction.ThanksCancelClick -> cancelThanks(state, action.postId)

            is FeedUiAction.ShareClick -> sharePost(state, action.postId)

            is FeedUiAction.BookmarkClick -> addBookmark(state, action.postId)

            is FeedUiAction.BookmarkCancelClick -> removeBookmark(state, action.postId)

            is FeedUiAction.PageClick -> movePage(state, action.page)

            FeedUiAction.TermsClick -> linkOpener.open(NeupLegalLinksDefaults.TERMS_URL)

            FeedUiAction.PrivacyPolicyClick -> {
                linkOpener.open(NeupLegalLinksDefaults.PRIVACY_POLICY_URL)
            }

            FeedUiAction.WelcomeHideTodayClick -> hideWelcomeToday()

            FeedUiAction.WelcomeCloseClick -> closeWelcome()

            FeedUiAction.PageInputSubmit -> submitPageInput(state)

            FeedUiAction.PageInputDismiss -> pageInputFieldState.clearText()
        }
    }

    private fun sendEvent(event: FeedUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, FeedMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> {
                        val mutation = FeedMutation.PostThanksChanged(
                            postId = change.postId,
                            thanksCount = change.thanksCount,
                            isThanked = change.isThanked
                        )
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.BookmarkChanged -> {
                        val mutation = FeedMutation.PostBookmarkChanged(
                            postId = change.post.id,
                            isBookmarked = change.post.isBookmarked
                        )
                        _uiState.update { reduce(it, mutation) }
                    }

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

    private fun showWelcome() {
        viewModelScope.launch {
            if (!isWelcomeHiddenUseCase()) {
                _uiState.update { reduce(it, FeedMutation.WelcomeShown) }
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

    private fun sendThanks(state: FeedUiState, postId: Long) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isReactionRequestable) return

        val post = state.loadState.loadedValue?.items?.find { post -> post.id == postId }

        viewModelScope.launch {
            sendThanksUseCase(postId)
                .onSuccess { thanks ->
                    post?.let { trackEvent(AnalyticsEvent.ThanksSend(postId, it.category)) }
                    handleThanksSuccess(postId, thanks.thanksCount, thanks.isThanked)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, FeedUiEvent.ShowActionFailedSnackbar)
                }
        }
    }

    private fun cancelThanks(state: FeedUiState, postId: Long) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isReactionRequestable) return

        viewModelScope.launch {
            cancelThanksUseCase(postId)
                .onSuccess { thanks ->
                    handleThanksSuccess(postId, thanks.thanksCount, thanks.isThanked)
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, FeedUiEvent.ShowActionFailedSnackbar)
                }
        }
    }

    private fun handleThanksSuccess(postId: Long, thanksCount: Int, isThanked: Boolean) {
        val mutation = FeedMutation.ThanksChanged(
            postId = postId,
            thanksCount = thanksCount,
            isThanked = isThanked
        )
        _uiState.update { reduce(it, mutation) }
    }

    private fun sharePost(state: FeedUiState, postId: Long) {
        val post = state.loadState.loadedValue?.items?.find { post -> post.id == postId } ?: return

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            when (postSharer.share(postId = postId, subjectName = post.subjectName)) {
                PostShareResult.SHARED -> {
                    trackEvent(AnalyticsEvent.PostShare(postId, post.category))
                }

                PostShareResult.LINK_COPIED -> {
                    trackEvent(AnalyticsEvent.PostShare(postId, post.category))
                    sendEvent(FeedUiEvent.ShowLinkCopiedSnackbar)
                }

                PostShareResult.CANCELED -> Unit

                PostShareResult.FAILED -> sendEvent(FeedUiEvent.ShowShareFailedSnackbar)
            }
        }
    }

    private fun addBookmark(state: FeedUiState, postId: Long) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isReactionRequestable) return

        viewModelScope.launch {
            addBookmarkUseCase(postId)
                .onSuccess { bookmark ->
                    val mutation = FeedMutation.BookmarkChanged(postId, bookmark.isBookmarked)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, FeedUiEvent.ShowBookmarkFailedSnackbar)
                }
        }
    }

    private fun removeBookmark(state: FeedUiState, postId: Long) {
        if (showLoginGuideIfLoggedOut(state)) return
        if (!state.isReactionRequestable) return

        viewModelScope.launch {
            removeBookmarkUseCase(postId)
                .onSuccess { bookmark ->
                    val mutation = FeedMutation.BookmarkChanged(postId, bookmark.isBookmarked)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception ->
                    handleRequestFailure(exception, FeedUiEvent.ShowBookmarkFailedSnackbar)
                }
        }
    }

    private fun showLoginGuideIfLoggedOut(state: FeedUiState): Boolean {
        val isLoggedOut = state.loginState == LoginState.LoggedOut
        if (isLoggedOut) loginGuide.show()

        return isLoggedOut
    }

    private fun handleRequestFailure(exception: Throwable, failedEvent: FeedUiEvent) {
        _uiState.update { reduce(it, FeedMutation.RequestFailed) }
        when ((exception as? ApiErrorException)?.code) {
            PostErrorCode.UNAUTHORIZED,
            PostErrorCode.INVALID_REFRESH_TOKEN -> loginGuide.show()

            PostErrorCode.TOO_MANY_REQUESTS -> sendEvent(FeedUiEvent.ShowTooManyRequestsSnackbar)

            else -> sendEvent(failedEvent)
        }
    }

    private fun movePage(state: FeedUiState, page: Int) {
        if (!state.isPageRequestEnabled) return

        fetchPage(page)
    }

    private fun hideWelcomeToday() {
        viewModelScope.launch { hideWelcomeTodayUseCase() }
    }

    private fun closeWelcome() {
        viewModelScope.launch { closeWelcomeUseCase() }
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