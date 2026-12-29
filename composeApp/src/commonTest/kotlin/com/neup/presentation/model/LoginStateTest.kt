package com.neup.presentation.model

import com.neup.domain.feature.user.model.UserBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class LoginStateTest {
    private val user = UserBoard(
        id = 1L,
        nickname = "모카",
        isNicknameConfirmed = true,
        nicknameChangeableAt = null
    )
    private val loginState = LoginState.LoggedIn(
        userId = 1L,
        nickname = "모카",
        isNicknameConfirmed = true
    )

    @Test
    fun `닉네임을 다시 바꿀 수 있는 때는 있을 때만 시각으로 바꾼다`() {
        val limitedUser = user.copy(nicknameChangeableAt = "2027-01-28T08:00:00Z")
        val changeableAt = Instant.parse("2027-01-28T08:00:00Z")

        assertEquals(loginState, user.toLoginState())
        assertEquals(
            loginState.copy(nicknameChangeableAt = changeableAt),
            limitedUser.toLoginState()
        )
    }
}