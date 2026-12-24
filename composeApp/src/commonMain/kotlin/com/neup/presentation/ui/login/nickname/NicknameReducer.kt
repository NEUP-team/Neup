package com.neup.presentation.ui.login.nickname

import com.neup.presentation.ui.login.nickname.model.NicknameMutation
import com.neup.presentation.ui.login.nickname.model.NicknameUiAction
import com.neup.presentation.ui.login.nickname.model.NicknameUiState

internal fun reduce(state: NicknameUiState, action: NicknameUiAction): NicknameUiState =
    when (action) {
        NicknameUiAction.SubmitClick -> {
            when {
                state.isSubmittable -> state.copy(isSubmitAttempted = true, isRequesting = true)

                state.isRequesting -> state

                else -> state.copy(isSubmitAttempted = true)
            }
        }
    }

internal fun reduce(state: NicknameUiState, mutation: NicknameMutation): NicknameUiState {
    val reduced = when (mutation) {
        NicknameMutation.RequestFailed -> state

        is NicknameMutation.InputEdited -> {
            state.copy(isInputValid = mutation.isValid, rejectedError = null)
        }

        is NicknameMutation.NicknameRejected -> state.copy(rejectedError = mutation.error)
    }

    return if (mutation is NicknameMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}