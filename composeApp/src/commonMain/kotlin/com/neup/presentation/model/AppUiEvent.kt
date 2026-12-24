package com.neup.presentation.model

sealed interface AppUiEvent {

    data object NavigateToLogin : AppUiEvent
}