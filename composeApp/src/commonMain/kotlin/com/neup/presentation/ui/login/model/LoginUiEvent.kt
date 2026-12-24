package com.neup.presentation.ui.login.model

sealed interface LoginUiEvent {

    data class NavigateToProvider(val provider: LoginProvider) : LoginUiEvent
}