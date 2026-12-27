package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiEvent {

    data object NavigateToNickname : MyPageUiEvent

    data object NavigateToMyPosts : MyPageUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyPageUiEvent

    data object NavigateToMyBookmarks : MyPageUiEvent

    data object ShowLoadFailedSnackbar : MyPageUiEvent

    data object ShowLogoutFailedSnackbar : MyPageUiEvent

    data object ShowWithdrawalFailedSnackbar : MyPageUiEvent

    data object ShowTooManyRequestsSnackbar : MyPageUiEvent
}