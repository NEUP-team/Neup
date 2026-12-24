package com.neup.presentation.model

sealed interface LoginState {
    data object Checking : LoginState

    data object LoggedOut : LoginState

    data class LoggedIn(val nickname: String?) : LoginState
}