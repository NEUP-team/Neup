package com.neup.presentation.ui.login.nickname.model

data class NicknameUiState(
    val isInputValid: Boolean = false,
    val rejectedError: NicknameError? = null,
    val isSubmitAttempted: Boolean = false,
    val isRequesting: Boolean = false
) {
    internal val isSubmittable: Boolean
        get() = isInputValid && !isRequesting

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