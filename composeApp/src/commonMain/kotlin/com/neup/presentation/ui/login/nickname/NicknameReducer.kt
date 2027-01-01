package com.neup.presentation.ui.login.nickname

import com.neup.presentation.ui.login.nickname.model.NicknameMutation
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiState

internal fun reduce(state: NicknameUiState, action: NicknameUiAction): NicknameUiState =
    when (action) {
        is NicknameUiAction.SideEffectOnly -> state

        NicknameUiAction.SubmitClick -> {
            when {
                state.isSubmittable -> state.copy(isSubmitAttempted = true, isRequesting = true)

                state.isSubmitEnabled -> state.copy(isSubmitAttempted = true)

                else -> state
            }
        }
    }

internal fun reduce(state: NicknameUiState, mutation: NicknameMutation): NicknameUiState {
    val reduced = when (mutation) {
        NicknameMutation.RequestFailed -> state

        is NicknameMutation.InputEdited -> {
            state.copy(
                isInputValid = mutation.isValid,
                isInputChanged = mutation.isChanged,
                rejectedError = null
            )
        }

        is NicknameMutation.ChangeableAtLoaded -> {
            val changeableAt = mutation.changeableAt?.takeIf { it > mutation.now }
            state.copy(changeableAt = changeableAt)
        }

        is NicknameMutation.NicknameRejected -> state.copy(rejectedError = mutation.error)
    }

    return if (mutation is NicknameMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}