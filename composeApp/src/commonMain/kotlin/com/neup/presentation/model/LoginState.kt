package com.neup.presentation.model

import com.neup.domain.feature.user.model.UserBoard

sealed interface LoginState {
    data object Checking : LoginState

    data object LoggedOut : LoginState

    data class LoggedIn(
        val nickname: String?,
        val isNicknameConfirmed: Boolean
    ) : LoginState
}

fun UserBoard.toLoginState(): LoginState = LoginState.LoggedIn(
    nickname = nickname,
    isNicknameConfirmed = isNicknameConfirmed
)