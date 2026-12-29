package com.neup.presentation.ui.mypage.settings.model

sealed interface SettingsUiEvent {

    data object NavigateBack : SettingsUiEvent

    data object NavigateToNicknameEdit : SettingsUiEvent

    data object ShowLogoutFailedSnackbar : SettingsUiEvent

    data object ShowWithdrawalFailedSnackbar : SettingsUiEvent

    data object ShowTooManyRequestsSnackbar : SettingsUiEvent
}