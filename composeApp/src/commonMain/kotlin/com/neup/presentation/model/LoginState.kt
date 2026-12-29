package com.neup.presentation.model

import com.neup.domain.feature.user.model.UserBoard
import kotlin.time.Instant

sealed interface LoginState {
    data object Checking : LoginState

    data object LoggedOut : LoginState

    data class LoggedIn(
        val userId: Long,
        val nickname: String?,
        val isNicknameConfirmed: Boolean,
        val nicknameChangeableAt: Instant? = null
    ) : LoginState
}

fun UserBoard.toLoginState(): LoginState = LoginState.LoggedIn(
    userId = id,
    nickname = nickname,
    isNicknameConfirmed = isNicknameConfirmed,
    nicknameChangeableAt = nicknameChangeableAt?.let { Instant.parse(it) }
)