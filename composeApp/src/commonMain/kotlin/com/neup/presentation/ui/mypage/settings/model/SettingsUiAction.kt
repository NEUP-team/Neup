package com.neup.presentation.ui.mypage.settings.model

sealed interface SettingsUiAction {

    sealed interface StateOnly : SettingsUiAction

    sealed interface SideEffectOnly : SettingsUiAction

    data object BackClick : SideEffectOnly

    data object NicknameClick : SideEffectOnly

    data object AnalyticsOnClick : StateOnly

    data object AnalyticsOffClick : SettingsUiAction

    data object AnalyticsConfirm : SettingsUiAction

    data object AnalyticsDismiss : StateOnly

    data object ReportsClick : SideEffectOnly

    data object TermsClick : SideEffectOnly

    data object PrivacyPolicyClick : SideEffectOnly

    data object LogoutClick : StateOnly

    data object LogoutConfirm : SettingsUiAction

    data object LogoutDismiss : StateOnly

    data object WithdrawalClick : StateOnly

    data object WithdrawalConfirm : SettingsUiAction

    data object WithdrawalDismiss : StateOnly
}