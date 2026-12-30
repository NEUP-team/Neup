package com.neup.presentation.ui.mypage.settings

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.mypage.settings.model.SettingsMutation
import com.neup.presentation.ui.mypage.settings.model.SettingsUiAction
import com.neup.presentation.ui.mypage.settings.model.SettingsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsReducerTest {
    private val loggedInState = SettingsUiState(
        loginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "모카",
            isNicknameConfirmed = true
        )
    )

    @Test
    fun `이용 기록은 확인을 눌러야 켠다`() {
        val openedState = reduce(loggedInState, SettingsUiAction.AnalyticsOnClick)
        val dismissedState = reduce(openedState, SettingsUiAction.AnalyticsDismiss)
        val confirmedState = reduce(openedState, SettingsUiAction.AnalyticsConfirm)

        assertTrue(openedState.isAnalyticsDialogVisible)
        assertFalse(openedState.isRequesting)
        assertEquals(loggedInState, dismissedState)
        assertFalse(confirmedState.isAnalyticsDialogVisible)
        assertTrue(confirmedState.isRequesting)
    }

    @Test
    fun `이용 기록은 묻지 않고 바로 끈다`() {
        val requestingState = reduce(loggedInState, SettingsUiAction.AnalyticsOffClick)

        assertFalse(requestingState.isAnalyticsDialogVisible)
        assertTrue(requestingState.isRequesting)
        assertEquals(loggedInState, reduce(requestingState, SettingsMutation.AnalyticsUpdated))
        assertEquals(loggedInState, reduce(requestingState, SettingsMutation.RequestFailed))
    }

    @Test
    fun `로그인하지 않았으면 이용 기록은 꺼진 것으로 보인다`() {
        val agreedState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "모카",
            isNicknameConfirmed = true,
            isAnalyticsAgreed = true
        )

        assertTrue(SettingsUiState(loginState = agreedState).isAnalyticsAgreed)
        assertFalse(loggedInState.isAnalyticsAgreed)
        assertFalse(SettingsUiState(loginState = LoginState.LoggedOut).isAnalyticsAgreed)
    }

    @Test
    fun `로그아웃은 확인을 눌러야 요청한다`() {
        val openedState = reduce(loggedInState, SettingsUiAction.LogoutClick)
        val dismissedState = reduce(openedState, SettingsUiAction.LogoutDismiss)
        val confirmedState = reduce(openedState, SettingsUiAction.LogoutConfirm)

        assertTrue(openedState.isLogoutDialogVisible)
        assertFalse(openedState.isRequesting)
        assertEquals(loggedInState, dismissedState)
        assertFalse(confirmedState.isLogoutDialogVisible)
        assertTrue(confirmedState.isRequesting)
    }

    @Test
    fun `로그아웃에 실패하면 창은 닫힌 채 다시 시도할 수 있다`() {
        val openedState = reduce(loggedInState, SettingsUiAction.LogoutClick)
        val requestingState = reduce(openedState, SettingsUiAction.LogoutConfirm)

        assertEquals(requestingState, reduce(requestingState, SettingsUiAction.LogoutConfirm))
        assertEquals(loggedInState, reduce(requestingState, SettingsMutation.RequestFailed))
    }

    @Test
    fun `탈퇴는 확인을 눌러야 요청한다`() {
        val openedState = reduce(loggedInState, SettingsUiAction.WithdrawalClick)
        val dismissedState = reduce(openedState, SettingsUiAction.WithdrawalDismiss)
        val confirmedState = reduce(openedState, SettingsUiAction.WithdrawalConfirm)

        assertTrue(openedState.isWithdrawalDialogVisible)
        assertFalse(openedState.isRequesting)
        assertEquals(loggedInState, dismissedState)
        assertFalse(confirmedState.isWithdrawalDialogVisible)
        assertTrue(confirmedState.isRequesting)
    }

    @Test
    fun `탈퇴에 실패하면 창은 닫힌 채 다시 시도할 수 있다`() {
        val openedState = reduce(loggedInState, SettingsUiAction.WithdrawalClick)
        val requestingState = reduce(openedState, SettingsUiAction.WithdrawalConfirm)

        assertEquals(loggedInState, reduce(requestingState, SettingsMutation.RequestFailed))
    }

    @Test
    fun `로그인 상태가 바뀌어도 진행 중인 요청은 풀리지 않는다`() {
        val requestingState = loggedInState.copy(isRequesting = true)
        val mutation = SettingsMutation.LoginStateChanged(LoginState.LoggedOut)

        val changedState = reduce(requestingState, mutation)

        assertEquals(LoginState.LoggedOut, changedState.loginState)
        assertTrue(changedState.isRequesting)
    }

    @Test
    fun `화면을 옮기는 누름은 상태를 바꾸지 않는다`() {
        assertEquals(loggedInState, reduce(loggedInState, SettingsUiAction.BackClick))
        assertEquals(loggedInState, reduce(loggedInState, SettingsUiAction.NicknameClick))
    }
}