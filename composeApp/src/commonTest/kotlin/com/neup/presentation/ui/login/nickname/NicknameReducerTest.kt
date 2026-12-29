package com.neup.presentation.ui.login.nickname

import com.neup.presentation.ui.login.nickname.model.NicknameError
import com.neup.presentation.ui.login.nickname.model.NicknameMode
import com.neup.presentation.ui.login.nickname.model.NicknameMutation
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class NicknameReducerTest {
    private val validState = NicknameUiState(isInputValid = true)
    private val changedState = NicknameUiState(
        mode = NicknameMode.EDIT,
        isInputValid = true,
        isInputChanged = true
    )
    private val now = Instant.parse("2026-12-30T00:00:00Z")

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
        val mutation = NicknameMutation.InputEdited(isValid = true, isChanged = true)
        val editedState = reduce(rejectedState, mutation)

        assertFalse(rejectedState.isRequesting)
        assertEquals(NicknameError.DUPLICATED, rejectedState.visibleError)
        assertNull(editedState.visibleError)
        assertTrue(editedState.isSubmittable)
    }

    @Test
    fun `저장을 누른 뒤에는 틀리게 고치면 바로 형식 오류를 보여 준다`() {
        val submittedState = reduce(validState, NicknameUiAction.SubmitClick)

        val mutation = NicknameMutation.InputEdited(isValid = false, isChanged = true)
        val editedState = reduce(submittedState, mutation)

        assertEquals(NicknameError.FORMAT, editedState.visibleError)
    }

    @Test
    fun `처음 정할 때는 채워진 닉네임 그대로도 저장할 수 있다`() {
        val mutation = NicknameMutation.InputEdited(isValid = true, isChanged = false)
        val filledState = reduce(NicknameUiState(mode = NicknameMode.SET), mutation)

        assertTrue(filledState.isSubmitEnabled)
        assertTrue(reduce(filledState, NicknameUiAction.SubmitClick).isRequesting)
    }

    @Test
    fun `바꿀 때는 지금 닉네임 그대로면 저장할 수 없고 눌러도 상태가 바뀌지 않는다`() {
        val mutation = NicknameMutation.InputEdited(isValid = true, isChanged = false)
        val filledState = reduce(NicknameUiState(mode = NicknameMode.EDIT), mutation)

        assertFalse(filledState.isSubmitEnabled)
        assertFalse(filledState.isSubmittable)
        assertEquals(filledState, reduce(filledState, NicknameUiAction.SubmitClick))
    }

    @Test
    fun `고쳤다가 지금 닉네임으로 되돌리면 다시 저장할 수 없다`() {
        val editedMutation = NicknameMutation.InputEdited(isValid = true, isChanged = true)
        val restoredMutation = NicknameMutation.InputEdited(isValid = true, isChanged = false)

        val editedState = reduce(NicknameUiState(mode = NicknameMode.EDIT), editedMutation)
        val restoredState = reduce(editedState, restoredMutation)

        assertTrue(editedState.isSubmitEnabled)
        assertFalse(restoredState.isSubmitEnabled)
    }

    @Test
    fun `쓸 수 없는 말이 거절되면 오류를 보여 주고 고치면 지운다`() {
        val requestingState = reduce(validState, NicknameUiAction.SubmitClick)
        val rejection = NicknameMutation.NicknameRejected(NicknameError.NOT_ALLOWED)
        val mutation = NicknameMutation.InputEdited(isValid = true, isChanged = true)

        val rejectedState = reduce(requestingState, rejection)

        assertEquals(NicknameError.NOT_ALLOWED, rejectedState.visibleError)
        assertFalse(rejectedState.isRequesting)
        assertNull(reduce(rejectedState, mutation).visibleError)
    }

    @Test
    fun `뒤로 가기는 상태를 바꾸지 않는다`() {
        assertEquals(validState, reduce(validState, NicknameUiAction.BackClick))
    }

    @Test
    fun `바꿀 수 있는 때가 아직 오지 않았으면 고쳐도 저장할 수 없다`() {
        val limitedState = reduce(
            changedState,
            NicknameMutation.ChangeableAtLoaded(changeableAt = now + 1.seconds, now = now)
        )

        assertTrue(limitedState.isChangeLimited)
        assertFalse(limitedState.isSubmitEnabled)
        assertEquals(limitedState, reduce(limitedState, NicknameUiAction.SubmitClick))
    }

    @Test
    fun `바꿀 수 있는 때가 됐거나 지났거나 값이 없으면 막지 않는다`() {
        listOf(now, now - 1.seconds, null).forEach { changeableAt ->
            val mutation = NicknameMutation.ChangeableAtLoaded(
                changeableAt = changeableAt,
                now = now
            )

            assertEquals(changedState, reduce(changedState, mutation))
        }
    }

    @Test
    fun `처음 정할 때는 바꿀 수 있는 때와 상관없이 저장할 수 있다`() {
        val mutation = NicknameMutation.ChangeableAtLoaded(changeableAt = now + 1.days, now = now)

        val state = reduce(validState, mutation)

        assertFalse(state.isChangeLimited)
        assertTrue(state.isSubmittable)
    }
}