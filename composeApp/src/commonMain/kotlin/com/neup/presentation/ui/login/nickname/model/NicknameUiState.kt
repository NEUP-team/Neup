package com.neup.presentation.ui.login.nickname.model

import kotlin.time.Instant

data class NicknameUiState(
    val mode: NicknameMode = NicknameMode.SET,
    val changeableAt: Instant? = null,
    val isInputValid: Boolean = false,
    val isInputChanged: Boolean = false,
    val rejectedError: NicknameError? = null,
    val isSubmitAttempted: Boolean = false,
    val isRequesting: Boolean = false
) {
    val isChangeLimited: Boolean
        get() = mode == NicknameMode.EDIT && changeableAt != null

    val isSubmitEnabled: Boolean
        get() = (mode == NicknameMode.SET || isInputChanged) && !isChangeLimited && !isRequesting

    internal val isSubmittable: Boolean
        get() = isInputValid && isSubmitEnabled

    val visibleError: NicknameError?
        get() = when {
            rejectedError != null -> rejectedError
            isSubmitAttempted && !isInputValid -> NicknameError.FORMAT
            else -> null
        }

    companion object {
        const val NICKNAME_MIN_LENGTH = 2
        const val NICKNAME_MAX_LENGTH = 12
    }
}