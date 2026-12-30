package com.neup.presentation.analytics

import com.neup.presentation.model.LoginState

fun updateAnalyticsUser(loginState: LoginState) {
    val userId = loginState.analyticsUserId
    if (userId == null) resetUser() else identifyUser(userId)
}