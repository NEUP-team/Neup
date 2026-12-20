package com.neup.presentation.ui.postwrite.model

sealed interface PostWriteUiEvent {

    data class NavigateToPostDetail(val postId: Long) : PostWriteUiEvent

    data object ShowSubmitFailedSnackbar : PostWriteUiEvent

    data object ProceedLeave : PostWriteUiEvent

    data object CancelLeave : PostWriteUiEvent
}