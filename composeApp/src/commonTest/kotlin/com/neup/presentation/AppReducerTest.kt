package com.neup.presentation

import com.neup.presentation.model.AppMutation
import com.neup.presentation.model.AppUiState
import com.neup.presentation.model.LoginState
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppReducerTest {
    private val loggedInState = AppUiState(
        loginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "모카",
            isNicknameConfirmed = true
        ),
        hasNewReaction = true
    )

    @Test
    fun `로그아웃하면 새 소식 표시를 지운다`() {
        val mutation = AppMutation.LoginStateChanged(LoginState.LoggedOut)

        val loggedOutState = reduce(loggedInState, mutation)

        assertEquals(LoginState.LoggedOut, loggedOutState.loginState)
        assertFalse(loggedOutState.hasNewReaction)
    }

    @Test
    fun `로그인한 채 정보만 바뀌면 새 소식 표시를 남긴다`() {
        val changedLoginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "새 이름",
            isNicknameConfirmed = true
        )

        val changedState = reduce(loggedInState, AppMutation.LoginStateChanged(changedLoginState))

        assertEquals(changedLoginState, changedState.loginState)
        assertTrue(changedState.hasNewReaction)
    }

    @Test
    fun `로그인해도 없던 새 소식 표시가 생기지 않는다`() {
        val mutation = AppMutation.LoginStateChanged(loggedInState.loginState)

        assertFalse(reduce(AppUiState(), mutation).hasNewReaction)
    }

    @Test
    fun `새 소식이 하나라도 있을 때만 표시한다`() {
        assertTrue(reduce(AppUiState(), AppMutation.UnseenReactionCountLoaded(1)).hasNewReaction)
        assertFalse(reduce(loggedInState, AppMutation.UnseenReactionCountLoaded(0)).hasNewReaction)
    }

    @Test
    fun `새 소식을 보면 표시를 지운다`() {
        assertFalse(reduce(loggedInState, AppMutation.ReactionsSeen).hasNewReaction)
    }

    @Test
    fun `로그인 안내는 열고 닫을 수 있다`() {
        val openedState = reduce(AppUiState(), AppMutation.LoginGuideChanged(isVisible = true))
        val closedState = reduce(openedState, AppMutation.LoginGuideChanged(isVisible = false))

        assertTrue(openedState.isLoginGuideDialogVisible)
        assertFalse(closedState.isLoginGuideDialogVisible)
    }

    @Test
    fun `이용 제한 안내는 열고 닫을 수 있다`() {
        val notice = RestrictionNotice(RestrictionType.ACCOUNT_SUSPENDED)

        val openedState = reduce(loggedInState, AppMutation.RestrictionNoticeChanged(notice))
        val closedState = reduce(openedState, AppMutation.RestrictionNoticeChanged(null))

        assertEquals(loggedInState.copy(restrictionNotice = notice), openedState)
        assertEquals(loggedInState, closedState)
    }
}