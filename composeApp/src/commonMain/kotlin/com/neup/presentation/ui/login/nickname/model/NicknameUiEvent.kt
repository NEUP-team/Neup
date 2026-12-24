package com.neup.presentation.ui.login.nickname.model

sealed interface NicknameUiEvent {

    data object NavigateToReturnRoute : NicknameUiEvent

    data object NavigateToLogin : NicknameUiEvent

    data object ShowSubmitFailedSnackbar : NicknameUiEvent
}