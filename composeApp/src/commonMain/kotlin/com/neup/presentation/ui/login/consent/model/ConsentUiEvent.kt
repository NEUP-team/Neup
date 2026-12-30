package com.neup.presentation.ui.login.consent.model

sealed interface ConsentUiEvent {

    data object NavigateBack : ConsentUiEvent

    data object NavigateToNickname : ConsentUiEvent

    data object NavigateToLogin : ConsentUiEvent

    data object ShowTermsChangedSnackbar : ConsentUiEvent

    data object ShowSubmitFailedSnackbar : ConsentUiEvent

    data object ShowDeclineFailedSnackbar : ConsentUiEvent

    data object ShowTooManyRequestsSnackbar : ConsentUiEvent
}