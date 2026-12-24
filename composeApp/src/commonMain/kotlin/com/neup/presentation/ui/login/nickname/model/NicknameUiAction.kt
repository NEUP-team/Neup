package com.neup.presentation.ui.login.nickname.model

sealed interface NicknameUiAction {

    data object SubmitClick : NicknameUiAction
}