package com.neup.presentation.model

sealed interface AppUiEvent {

    data object NavigateToLogin : AppUiEvent

    data object NavigateToConsent : AppUiEvent

    data object NavigateToFeed : AppUiEvent

    data object ShowLoggedOutSnackbar : AppUiEvent

    data object ShowWithdrawnSnackbar : AppUiEvent
}