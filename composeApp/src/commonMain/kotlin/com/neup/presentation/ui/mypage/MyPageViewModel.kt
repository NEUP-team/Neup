package com.neup.presentation.ui.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetMyPostsUseCase
import com.neup.domain.feature.post.usecase.GetMyStatsUseCase
import com.neup.domain.feature.post.usecase.GetThankedPostsUseCase
import com.neup.presentation.LoginSession
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.model.PostChange
import com.neup.presentation.ui.feed.model.toUiModel
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiEvent
import com.neup.presentation.ui.mypage.model.MyPageUiState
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
    private val getThankedPostsUseCase: GetThankedPostsUseCase,
    private val getMyPostsUseCase: GetMyPostsUseCase,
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
        when (action) {
            MyPageUiAction.SettingsClick -> sendEvent(MyPageUiEvent.NavigateToSettings)

            MyPageUiAction.ThanksViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyThanks)

            MyPageUiAction.PostsViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyPosts)

            is MyPageUiAction.PostClick -> {
                sendEvent(MyPageUiEvent.NavigateToPostDetail(action.postId))
            }

            MyPageUiAction.BookmarksViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyBookmarks)

            MyPageUiAction.CommentsViewAllClick -> sendEvent(MyPageUiEvent.NavigateToMyComments)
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

                    is PostChange.ThanksToggled -> {
                        val mutation = MyPageMutation.ThanksToggled(change.post)
                        _uiState.update { reduce(it, mutation) }
                    }

                    is PostChange.BookmarkChanged -> {
                        val mutation = MyPageMutation.BookmarkChanged(change.post.isBookmarked)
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
                        fetchMyStats()
                    }

                    is PostChange.MyCommentCreated -> {
                        _uiState.update { reduce(it, MyPageMutation.MyCommentCreated) }
                    }

                    is PostChange.MyCommentDeleted -> {
                        _uiState.update { reduce(it, MyPageMutation.MyCommentDeleted) }
                    }
                }
            }
        }
    }

    private fun fetchMyPage() {
        viewModelScope.launch {
            val statsDeferred = async { getMyStatsUseCase() }
            val thankedPostsDeferred = async { getThankedPostsUseCase() }
            val postsDeferred = async { getMyPostsUseCase() }
            val stats = statsDeferred.await().getOrNull()
            val thankedPosts = thankedPostsDeferred.await().getOrNull()
            val posts = postsDeferred.await().getOrNull()

            if (stats == null || thankedPosts == null || posts == null) {
                _uiState.update { reduce(it, MyPageMutation.MyPageLoadFailed) }
                sendEvent(MyPageUiEvent.ShowLoadFailedSnackbar)
                return@launch
            }

            val data = MyPageData(
                stats = stats.toUiModel(),
                thankedPosts = thankedPosts.toUiModel(),
                posts = posts.toMyPostsUiModel()
            )
            _uiState.update { reduce(it, MyPageMutation.MyPageLoaded(data)) }
        }
    }

    private fun fetchMyStats() {
        viewModelScope.launch {
            getMyStatsUseCase()
                .onSuccess { stats ->
                    _uiState.update { reduce(it, MyPageMutation.MyStatsLoaded(stats.toUiModel())) }
                }
                .onFailure { sendEvent(MyPageUiEvent.ShowLoadFailedSnackbar) }
        }
    }
}