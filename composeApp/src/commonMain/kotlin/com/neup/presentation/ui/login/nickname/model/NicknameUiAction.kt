package com.neup.presentation.ui.login.nickname.model

sealed interface NicknameUiAction {

    sealed interface SideEffectOnly : NicknameUiAction

    data object BackClick : SideEffectOnly

    data object SubmitClick : NicknameUiAction
}