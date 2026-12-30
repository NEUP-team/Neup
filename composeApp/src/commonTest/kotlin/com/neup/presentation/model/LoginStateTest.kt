package com.neup.presentation.model

import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.UserBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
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
    private val consent = ConsentBoard(
        termsVersion = 2,
        isRequired = false,
        termsAgreedAt = "2026-12-30T00:00:00Z",
        isAnalyticsAgreed = false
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

    @Test
    fun `약관에 동의한 사람만 로그인한 것으로 본다`() {
        val requiredConsent = consent.copy(isRequired = true, termsAgreedAt = null)
        val agreedUser = LoginUserBoard(user = user, consent = consent)
        val requiredUser = LoginUserBoard(user = user, consent = requiredConsent)

        assertEquals(loginState, agreedUser.toLoginState())
        assertEquals(
            LoginState.ConsentRequired(termsVersion = 2, loggedInState = loginState),
            requiredUser.toLoginState()
        )
    }

    @Test
    fun `로그인하지 않았거나 동의가 필요하면 로그인이 필요한 것으로 본다`() {
        val consentRequired = LoginState.ConsentRequired(
            termsVersion = 2,
            loggedInState = loginState
        )

        assertTrue(LoginState.LoggedOut.isLoginRequired)
        assertTrue(consentRequired.isLoginRequired)
        assertFalse(LoginState.Checking.isLoginRequired)
        assertFalse(loginState.isLoginRequired)
    }

    @Test
    fun `이용 기록은 동의한 채 로그인한 사람의 것만 모은다`() {
        val analyticsConsent = consent.copy(isAnalyticsAgreed = true)
        val agreedUser = LoginUserBoard(user = user, consent = analyticsConsent)
        val requiredUser = agreedUser.copy(consent = analyticsConsent.copy(isRequired = true))
        val refusedUser = agreedUser.copy(consent = consent)

        assertEquals(1L, agreedUser.toLoginState().analyticsUserId)
        assertNull(requiredUser.toLoginState().analyticsUserId)
        assertNull(refusedUser.toLoginState().analyticsUserId)
        assertNull(LoginState.LoggedOut.analyticsUserId)
        assertNull(LoginState.Checking.analyticsUserId)
    }
}