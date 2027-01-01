package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiEvent {

    data object NavigateToSettings : MyPageUiEvent

    data object NavigateToMyThanks : MyPageUiEvent

    data object NavigateToMyPosts : MyPageUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyPageUiEvent

    data object NavigateToMyBookmarks : MyPageUiEvent

    data object NavigateToMyComments : MyPageUiEvent

    data object ShowLoadFailedSnackbar : MyPageUiEvent
}