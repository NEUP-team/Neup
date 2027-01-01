package com.neup.presentation.ui.mypage.mycomments.model

sealed interface MyCommentsUiEvent {

    data object NavigateBack : MyCommentsUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyCommentsUiEvent

    data object ShowLoadFailedSnackbar : MyCommentsUiEvent
}