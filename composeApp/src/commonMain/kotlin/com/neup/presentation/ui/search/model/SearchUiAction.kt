package com.neup.presentation.ui.search.model

sealed interface SearchUiAction {

    sealed interface StateOnly : SearchUiAction

    sealed interface SideEffectOnly : SearchUiAction

    data object SearchClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data class PageClick(val page: Int) : SearchUiAction

    data object PageInputClick : StateOnly

    data object PageInputSubmit : SearchUiAction

    data object PageInputDismiss : SearchUiAction
}