package com.neup.presentation.ui.mypage.myreports.model

sealed interface MyReportsUiEvent {

    data object NavigateBack : MyReportsUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyReportsUiEvent

    data class NavigateToCommentPostDetail(
        val postId: Long,
        val commentId: Long
    ) : MyReportsUiEvent

    data object ShowLoadFailedSnackbar : MyReportsUiEvent
}