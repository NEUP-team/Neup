package com.neup.presentation.model

import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.UserBoard
import kotlin.time.Instant

sealed interface LoginState {
    val isLoginRequired: Boolean
        get() = this is LoggedOut || this is ConsentRequired

    data object Checking : LoginState

    data object LoggedOut : LoginState

    data class ConsentRequired(
        val termsVersion: Int,
        val loggedInState: LoggedIn
    ) : LoginState

    data class LoggedIn(
        val userId: Long,
        val nickname: String?,
        val isNicknameConfirmed: Boolean,
        val nicknameChangeableAt: Instant? = null
    ) : LoginState
}

fun LoginUserBoard.toLoginState(): LoginState = consent.toLoginState(user.toLoginState())

fun ConsentBoard.toLoginState(loggedInState: LoginState.LoggedIn): LoginState =
    if (isRequired) {
        LoginState.ConsentRequired(termsVersion = termsVersion, loggedInState = loggedInState)
    } else {
        loggedInState
    }

fun UserBoard.toLoginState(): LoginState.LoggedIn = LoginState.LoggedIn(
    userId = id,
    nickname = nickname,
    isNicknameConfirmed = isNicknameConfirmed,
    nicknameChangeableAt = nicknameChangeableAt?.let { Instant.parse(it) }
)