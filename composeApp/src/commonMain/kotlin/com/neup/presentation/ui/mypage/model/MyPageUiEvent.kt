package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiEvent {

    data class NavigateToPostDetail(val postId: Long) : MyPageUiEvent

    data object ShowLoadFailedSnackbar : MyPageUiEvent
}