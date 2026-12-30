package com.neup.presentation.ui.mypage.settings.model

import com.neup.presentation.model.LoginState

internal sealed interface SettingsMutation {

    sealed interface RequestFinished : SettingsMutation

    data object RequestFailed : RequestFinished

    data object AnalyticsUpdated : RequestFinished

    data class LoginStateChanged(val loginState: LoginState) : SettingsMutation
}