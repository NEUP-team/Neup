package com.neup.presentation.ui.login.nickname

import com.neup.presentation.ui.login.nickname.model.NicknameError
import com.neup.presentation.ui.login.nickname.model.NicknameMutation
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NicknameReducerTest {
    private val validState = NicknameUiState(isInputValid = true)

    @Test
    fun `아직 저장을 누르지 않았으면 형식 오류를 보여 주지 않는다`() {
        assertNull(NicknameUiState(isInputValid = false).visibleError)
    }

    @Test
    fun `형식이 틀린 채 저장하면 요청하지 않고 오류를 보여 준다`() {
        val submittedState = reduce(NicknameUiState(), NicknameUiAction.SubmitClick)

        assertFalse(submittedState.isRequesting)
        assertEquals(NicknameError.FORMAT, submittedState.visibleError)
    }

    @Test
    fun `형식이 맞으면 요청을 시작하고 요청 중에는 다시 누를 수 없다`() {
        val requestingState = reduce(validState, NicknameUiAction.SubmitClick)

        assertTrue(requestingState.isRequesting)
        assertFalse(requestingState.isSubmittable)
        assertEquals(requestingState, reduce(requestingState, NicknameUiAction.SubmitClick))
    }

    @Test
    fun `요청 중에 입력이 틀려도 다시 누르면 상태가 바뀌지 않는다`() {
        val requestingState = NicknameUiState(isInputValid = false, isRequesting = true)

        assertEquals(requestingState, reduce(requestingState, NicknameUiAction.SubmitClick))
    }

    @Test
    fun `요청이 실패하면 오류 없이 다시 저장할 수 있다`() {
        val requestingState = reduce(validState, NicknameUiAction.SubmitClick)

        val failedState = reduce(requestingState, NicknameMutation.RequestFailed)

        assertTrue(failedState.isSubmittable)
        assertNull(failedState.visibleError)
    }

    @Test
    fun `이미 쓰는 닉네임이면 고칠 때까지 오류를 보여 준다`() {
        val requestingState = reduce(validState, NicknameUiAction.SubmitClick)
        val rejection = NicknameMutation.NicknameRejected(NicknameError.DUPLICATED)

        val rejectedState = reduce(requestingState, rejection)
        val editedState = reduce(rejectedState, NicknameMutation.InputEdited(isValid = true))

        assertFalse(rejectedState.isRequesting)
        assertEquals(NicknameError.DUPLICATED, rejectedState.visibleError)
        assertNull(editedState.visibleError)
        assertTrue(editedState.isSubmittable)
    }

    @Test
    fun `저장을 누른 뒤에는 틀리게 고치면 바로 형식 오류를 보여 준다`() {
        val submittedState = reduce(validState, NicknameUiAction.SubmitClick)

        val editedState = reduce(submittedState, NicknameMutation.InputEdited(isValid = false))

        assertEquals(NicknameError.FORMAT, editedState.visibleError)
    }
}