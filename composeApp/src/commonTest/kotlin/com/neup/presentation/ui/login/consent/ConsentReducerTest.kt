package com.neup.presentation.ui.login.consent

import com.neup.presentation.ui.login.consent.model.ConsentMutation
import com.neup.presentation.ui.login.consent.model.ConsentUiAction
import com.neup.presentation.ui.login.consent.model.ConsentUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConsentReducerTest {
    private val openedState = ConsentUiState(termsVersion = 1)
    private val agreedState = openedState.copy(isOver14Checked = true, isTermsChecked = true)

    @Test
    fun `처음에는 모두 체크하지 않은 채로 시작한다`() {
        assertFalse(openedState.isOver14Checked)
        assertFalse(openedState.isTermsChecked)
        assertFalse(openedState.isAnalyticsChecked)
        assertFalse(openedState.isSubmitEnabled)
    }

    @Test
    fun `필수 두 가지를 모두 체크해야 계속할 수 있다`() {
        val over14State = reduce(openedState, ConsentUiAction.Over14Toggle(true))
        val termsState = reduce(openedState, ConsentUiAction.TermsToggle(true))
        val bothState = reduce(over14State, ConsentUiAction.TermsToggle(true))

        assertFalse(over14State.isSubmitEnabled)
        assertFalse(termsState.isSubmitEnabled)
        assertTrue(bothState.isSubmitEnabled)
    }

    @Test
    fun `필수를 다시 풀면 계속할 수 없다`() {
        val uncheckedState = reduce(agreedState, ConsentUiAction.Over14Toggle(false))

        assertFalse(uncheckedState.isSubmitEnabled)
    }

    @Test
    fun `선택은 계속할 수 있는지를 바꾸지 않는다`() {
        val analyticsOnlyState = reduce(openedState, ConsentUiAction.AnalyticsToggle(true))
        val allCheckedState = reduce(agreedState, ConsentUiAction.AnalyticsToggle(true))

        assertTrue(analyticsOnlyState.isAnalyticsChecked)
        assertFalse(analyticsOnlyState.isSubmitEnabled)
        assertTrue(allCheckedState.isSubmitEnabled)
    }

    @Test
    fun `동의할 약관을 아직 모르면 체크해도 계속할 수 없다`() {
        val unknownState = agreedState.copy(termsVersion = null)

        assertFalse(unknownState.isSubmitEnabled)
        assertEquals(unknownState, reduce(unknownState, ConsentUiAction.SubmitClick))
    }

    @Test
    fun `필수를 체크하지 않고 누르면 요청하지 않는다`() {
        assertEquals(openedState, reduce(openedState, ConsentUiAction.SubmitClick))
    }

    @Test
    fun `요청 중에는 다시 누를 수 없고 실패하면 체크를 남긴 채 다시 누를 수 있다`() {
        val requestingState = reduce(agreedState, ConsentUiAction.SubmitClick)
        val failedState = reduce(requestingState, ConsentMutation.RequestFailed)

        assertTrue(requestingState.isRequesting)
        assertFalse(requestingState.isSubmitEnabled)
        assertEquals(agreedState, failedState)
    }

    @Test
    fun `나가는 중에는 동의할 수 없다`() {
        val decliningState = reduce(agreedState, ConsentUiAction.DeclineClick)

        assertTrue(decliningState.isRequesting)
        assertFalse(decliningState.isSubmitEnabled)
    }

    @Test
    fun `약관이 바뀌면 이용약관만 다시 체크하게 한다`() {
        val state = agreedState.copy(isAnalyticsChecked = true)

        val changedState = reduce(state, ConsentMutation.TermsVersionChanged(2))

        assertEquals(state.copy(termsVersion = 2, isTermsChecked = false), changedState)
    }

    @Test
    fun `같은 약관을 다시 받으면 체크를 그대로 둔다`() {
        assertEquals(agreedState, reduce(agreedState, ConsentMutation.TermsVersionChanged(1)))
    }
}