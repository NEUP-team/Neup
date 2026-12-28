package com.neup.presentation.model

sealed interface AppUiAction {

    data object LoginGuideRequest : AppUiAction

    data object LoginGuideConfirm : AppUiAction

    data object LoginGuideDismiss : AppUiAction
}