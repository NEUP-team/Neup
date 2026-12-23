package com.neup.presentation.ui.mypage.mybookmarks.model

sealed interface MyBookmarksUiEvent {

    data object NavigateBack : MyBookmarksUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyBookmarksUiEvent

    data object ShowLoadFailedSnackbar : MyBookmarksUiEvent
}