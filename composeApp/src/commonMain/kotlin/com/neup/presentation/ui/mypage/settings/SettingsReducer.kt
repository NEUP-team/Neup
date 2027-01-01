package com.neup.presentation.ui.mypage.settings

import com.neup.presentation.ui.mypage.settings.model.SettingsMutation
import com.neup.presentation.ui.mypage.settings.model.SettingsUiAction
import com.neup.presentation.ui.mypage.settings.model.SettingsUiState

internal fun reduce(state: SettingsUiState, action: SettingsUiAction): SettingsUiState =
    when (action) {
        is SettingsUiAction.SideEffectOnly -> state

        SettingsUiAction.AnalyticsOnClick -> state.copy(isAnalyticsDialogVisible = true)

        SettingsUiAction.AnalyticsOffClick -> state.copy(isRequesting = true)

        SettingsUiAction.AnalyticsConfirm -> {
            state.copy(isRequesting = true, isAnalyticsDialogVisible = false)
        }

        SettingsUiAction.AnalyticsDismiss -> state.copy(isAnalyticsDialogVisible = false)

        SettingsUiAction.LogoutClick -> state.copy(isLogoutDialogVisible = true)

        SettingsUiAction.LogoutConfirm -> {
            state.copy(isRequesting = true, isLogoutDialogVisible = false)
        }

        SettingsUiAction.LogoutDismiss -> state.copy(isLogoutDialogVisible = false)

        SettingsUiAction.WithdrawalClick -> state.copy(isWithdrawalDialogVisible = true)

        SettingsUiAction.WithdrawalConfirm -> {
            state.copy(isRequesting = true, isWithdrawalDialogVisible = false)
        }

        SettingsUiAction.WithdrawalDismiss -> state.copy(isWithdrawalDialogVisible = false)
    }

internal fun reduce(state: SettingsUiState, mutation: SettingsMutation): SettingsUiState {
    val reduced = when (mutation) {
        SettingsMutation.RequestFailed -> state

        SettingsMutation.AnalyticsUpdated -> state

        is SettingsMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)
    }

    return if (mutation is SettingsMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}