package com.neup.presentation.ui.login.nickname.model

internal sealed interface NicknameMutation {

    sealed interface RequestFinished : NicknameMutation

    data object RequestFailed : RequestFinished

    data class InputEdited(
        val isValid: Boolean,
        val isChanged: Boolean
    ) : NicknameMutation

    data class NicknameRejected(val error: NicknameError) : RequestFinished
}