package com.neup.presentation.ui.mypage.mythanks.model

sealed interface MyThanksUiAction {

    sealed interface SideEffectOnly : MyThanksUiAction

    data object BackClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object EndReach : MyThanksUiAction

    data object LoadMoreClick : MyThanksUiAction
}