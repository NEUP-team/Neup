package com.neup.presentation.ui.postwrite.model

sealed interface PostWriteUiEvent {

    data class NavigateToPostDetail(val postId: Long) : PostWriteUiEvent

    data object NavigateToFeed : PostWriteUiEvent

    data object ShowLoginGuide : PostWriteUiEvent

    data object ShowLoadFailedSnackbar : PostWriteUiEvent

    data object ShowTooManyRequestsSnackbar : PostWriteUiEvent

    data object ShowInputInvalidSnackbar : PostWriteUiEvent

    data object ShowPostHiddenSnackbar : PostWriteUiEvent

    data object ShowSubmitFailedSnackbar : PostWriteUiEvent

    data object ShowUpdateFailedSnackbar : PostWriteUiEvent

    data object ProceedLeave : PostWriteUiEvent

    data object CancelLeave : PostWriteUiEvent
}