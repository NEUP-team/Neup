package com.neup.presentation.ui.login.nickname.model

import kotlin.time.Instant

internal sealed interface NicknameMutation {

    sealed interface RequestFinished : NicknameMutation

    data object RequestFailed : RequestFinished

    data class InputEdited(
        val isValid: Boolean,
        val isChanged: Boolean
    ) : NicknameMutation

    data class ChangeableAtLoaded(
        val changeableAt: Instant?,
        val now: Instant
    ) : NicknameMutation

    data class NicknameRejected(val error: NicknameError) : RequestFinished
}