package com.neup.presentation.analytics

sealed interface AnalyticsEvent {
    val name: String
    val properties: Map<String, Any>

    data class AppOpen(val isLoggedIn: Boolean) : AnalyticsEvent {
        override val name = "app_open"
        override val properties = mapOf("is_logged_in" to isLoggedIn)
    }

    data class LoginComplete(val isFirstLogin: Boolean) : AnalyticsEvent {
        override val name = "login_complete"
        override val properties = mapOf("is_first_login" to isFirstLogin)
    }
}