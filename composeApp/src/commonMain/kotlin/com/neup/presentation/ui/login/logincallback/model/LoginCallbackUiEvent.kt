package com.neup.presentation.ui.login.logincallback.model

sealed interface LoginCallbackUiEvent {

    data object NavigateToReturnRoute : LoginCallbackUiEvent

    data object NavigateToConsent : LoginCallbackUiEvent

    data object NavigateToNickname : LoginCallbackUiEvent

    data object NavigateToLogin : LoginCallbackUiEvent

    data object ShowLoginFailedSnackbar : LoginCallbackUiEvent

    data object ShowAccountRestoredSnackbar : LoginCallbackUiEvent
}