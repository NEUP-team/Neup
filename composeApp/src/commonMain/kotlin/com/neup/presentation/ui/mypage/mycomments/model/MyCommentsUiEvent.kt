package com.neup.presentation.ui.mypage.mycomments.model

sealed interface MyCommentsUiEvent {

    data object NavigateBack : MyCommentsUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyCommentsUiEvent

    data class NavigateToCommentPostDetail(
        val postId: Long,
        val commentId: Long
    ) : MyCommentsUiEvent

    data object ShowLoadFailedSnackbar : MyCommentsUiEvent

    data object ShowTooManyRequestsSnackbar : MyCommentsUiEvent

    data object ShowCommentNotFoundSnackbar : MyCommentsUiEvent

    data object ShowCommentNotDeletableSnackbar : MyCommentsUiEvent

    data object ShowCommentDeleteFailedSnackbar : MyCommentsUiEvent
}