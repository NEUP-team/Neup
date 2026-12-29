package com.neup.presentation.ui.login.nickname.model

sealed interface NicknameUiEvent {

    data object NavigateBack : NicknameUiEvent

    data object NavigateToLogin : NicknameUiEvent

    data object ShowChangedSnackbar : NicknameUiEvent

    data object ShowSubmitFailedSnackbar : NicknameUiEvent

    data object ShowChangeLimitedSnackbar : NicknameUiEvent

    data object ShowTooManyRequestsSnackbar : NicknameUiEvent

    data object ShowDailyLimitExceededSnackbar : NicknameUiEvent

    data object ShowWriteSuspendedSnackbar : NicknameUiEvent
}