package com.neup.presentation.ui.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neup.domain.feature.post.usecase.GetMyPostsUseCase
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiEvent
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.toMyPostUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyPageViewModel(
    private val getMyPostsUseCase: GetMyPostsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyPageUiState())
    val uiState: StateFlow<MyPageUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyPageUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyPageUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchMyPosts()
    }

    fun onAction(action: MyPageUiAction) {
        when (action) {
            is MyPageUiAction.PostClick -> {
                sendEvent(MyPageUiEvent.NavigateToPostDetail(action.postId))
            }
        }
    }

    private fun sendEvent(event: MyPageUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }

    private fun fetchMyPosts() {
        viewModelScope.launch {
            getMyPostsUseCase()
                .onSuccess { posts ->
                    val postUiModels = posts.map { it.toMyPostUiModel() }
                    _uiState.update { reduce(it, MyPageMutation.MyPostsLoaded(postUiModels)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyPageMutation.MyPostsLoadFailed) }
                    sendEvent(MyPageUiEvent.ShowLoadFailedSnackbar)
                }
        }
    }
}