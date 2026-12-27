package com.neup.presentation.ui.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.post.usecase.GetBookmarkedPostsUseCase
import com.neup.domain.feature.post.usecase.GetMyPostsUseCase
import com.neup.domain.feature.post.usecase.GetMyStatsUseCase
import com.neup.domain.feature.user.usecase.WithdrawUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageErrorCode
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiEvent
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.toMyBookmarksUiModel
import com.neup.presentation.ui.mypage.model.toMyPostsUiModel
import com.neup.presentation.ui.mypage.model.toUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyPageViewModel(
    private val getMyStatsUseCase: GetMyStatsUseCase,
    private val getMyPostsUseCase: GetMyPostsUseCase,
    private val getBookmarkedPostsUseCase: GetBookmarkedPostsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val withdrawUseCase: WithdrawUseCase,
    private val loginSession: LoginSession,
    private val postChangeBus: PostChangeBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyPageUiState())
    val uiState: StateFlow<MyPageUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyPageUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyPageUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observeLoginState()
        observePostChange()
        fetchMyPage()
    }

    fun onAction(action: MyPageUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyPageUiState, action: MyPageUiAction) {
        when (action) {
            is MyPageUiAction.StateOnly -> Unit

            MyPageUiAction.NicknameClick -> sendEvent(MyPageUiEvent.NavigateToNickname)

            MyPageUiAction.LogoutClick -> logout(state)

            MyPageUiAction.PostsViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyPosts)

            is MyPageUiAction.PostClick -> {
                sendEvent(MyPageUiEvent.NavigateToPostDetail(action.postId))
            }

            MyPageUiAction.BookmarksViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyBookmarks)

            MyPageUiAction.WithdrawalConfirm -> withdraw(state)
        }
    }

    private fun sendEvent(event: MyPageUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            loginSession.loginState.collect { loginState ->
                _uiState.update { reduce(it, MyPageMutation.LoginStateChanged(loginState)) }
            }
        }
    }

    private fun observePostChange() {
        viewModelScope.launch {
            postChangeBus.changes.collect { change ->
                when (change) {
                    is PostChange.ThanksChanged -> Unit

                    is PostChange.BookmarkChanged -> {
                        val mutation = MyPageMutation.BookmarkChanged(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Updated -> {
                        val mutation = MyPageMutation.PostUpdated(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.Deleted -> {
                        val mutation = MyPageMutation.PostDeleted(
                            postId = change.postId,
                            thanksCount = change.thanksCount
                        )
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
    }

    private fun fetchMyPage() {
        viewModelScope.launch {
            val statsDeferred = async { getMyStatsUseCase() }
            val postsDeferred = async { getMyPostsUseCase() }
            val bookmarksDeferred = async { getBookmarkedPostsUseCase() }
            val stats = statsDeferred.await().getOrNull()
            val posts = postsDeferred.await().getOrNull()
            val bookmarks = bookmarksDeferred.await().getOrNull()

            if (stats == null || posts == null || bookmarks == null) {
                _uiState.update { reduce(it, MyPageMutation.MyPageLoadFailed) }
                sendEvent(MyPageUiEvent.ShowLoadFailedSnackbar)
                return@launch
            }

            val data = MyPageData(
                stats = stats.toUiModel(),
                posts = posts.toMyPostsUiModel(),
                bookmarks = bookmarks.toMyBookmarksUiModel()
            )
            _uiState.update { reduce(it, MyPageMutation.MyPageLoaded(data)) }
        }
    }

    private fun logout(state: MyPageUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            logoutUseCase()
                .onSuccess {
                    loginSession.update(LoginState.LoggedOut)
                    _uiState.update { reduce(it, MyPageMutation.LoggedOut) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyPageMutation.RequestFailed) }
                    sendEvent(MyPageUiEvent.ShowLogoutFailedSnackbar)
                }
        }
    }

    private fun withdraw(state: MyPageUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            withdrawUseCase()
                .onSuccess {
                    loginSession.completeWithdrawal()
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, MyPageMutation.RequestFailed) }
                    sendEvent(withdrawalFailedEvent(exception))
                }
        }
    }

    private fun withdrawalFailedEvent(exception: Throwable): MyPageUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            MyPageErrorCode.TOO_MANY_REQUESTS -> MyPageUiEvent.ShowTooManyRequestsSnackbar
            else -> MyPageUiEvent.ShowWithdrawalFailedSnackbar
        }
}