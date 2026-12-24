package com.neup.presentation.model

sealed interface AppUiAction {

    sealed interface StateOnly : AppUiAction

    data object LoginGuideRequest : StateOnly

    data object LoginGuideConfirm : AppUiAction

    data object LoginGuideDismiss : StateOnly
}