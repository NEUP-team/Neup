package com.neup.presentation.ui.login.model

sealed interface LoginUiAction {

    data class ProviderClick(val provider: LoginProvider) : LoginUiAction

    data object TermsClick : LoginUiAction

    data object PrivacyPolicyClick : LoginUiAction
}