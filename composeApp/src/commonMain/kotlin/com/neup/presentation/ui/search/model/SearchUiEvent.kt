package com.neup.presentation.ui.search.model

sealed interface SearchUiEvent {

    data object HideKeyboard : SearchUiEvent

    data object ShowLoadFailedSnackbar : SearchUiEvent

    data object ShowTooManyRequestsSnackbar : SearchUiEvent
}