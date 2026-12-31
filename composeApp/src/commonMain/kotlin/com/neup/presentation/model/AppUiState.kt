package com.neup.presentation.model

data class AppUiState(
    val loginState: LoginState = LoginState.Checking,
    val hasNewReaction: Boolean = false,
    val isLoginGuideDialogVisible: Boolean = false,
    val restrictionNotice: RestrictionNotice? = null
)