package com.neup.presentation

import com.neup.domain.feature.user.model.UserBoard
import com.neup.presentation.model.LoginState
import kotlin.test.Test
import kotlin.test.assertEquals

class LoginSessionTest {
    private val user = UserBoard(
        id = 1L,
        nickname = "모카",
        isNicknameConfirmed = true,
        nicknameChangeableAt = null
    )
    private val loggedInState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "뜨개구리",
        isNicknameConfirmed = true,
        isAnalyticsAgreed = true
    )

    @Test
    fun `닉네임을 바꿔도 이용 기록 동의는 그대로 둔다`() {
        val session = LoginSession()

        session.update(loggedInState)
        session.updateUser(user)
        val agreedState = session.loginState.value
        session.update(loggedInState.copy(isAnalyticsAgreed = false))
        session.updateUser(user)
        val refusedState = session.loginState.value

        assertEquals(loggedInState.copy(nickname = "모카"), agreedState)
        assertEquals(
            loggedInState.copy(nickname = "모카", isAnalyticsAgreed = false),
            refusedState
        )
    }

    @Test
    fun `이용 기록 동의는 로그인한 동안에만 바뀐다`() {
        val session = LoginSession()

        session.update(loggedInState)
        session.updateAnalyticsAgreed(false)
        val changedState = session.loginState.value
        session.update(LoginState.LoggedOut)
        session.updateAnalyticsAgreed(true)
        val loggedOutState = session.loginState.value

        assertEquals(loggedInState.copy(isAnalyticsAgreed = false), changedState)
        assertEquals(LoginState.LoggedOut, loggedOutState)
    }
}