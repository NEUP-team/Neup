package com.neup.presentation.ui.mypage.settings.model

import com.neup.presentation.model.LoginState

data class SettingsUiState(
    val loginState: LoginState = LoginState.Checking,
    val isRequesting: Boolean = false,
    val isLogoutDialogVisible: Boolean = false,
    val isWithdrawalDialogVisible: Boolean = false
)