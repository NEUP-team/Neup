package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailUiAction {

    sealed interface SideEffectOnly : PostDetailUiAction

    data object BackClick : SideEffectOnly

    data class StarterLinkClick(val url: String) : SideEffectOnly

    data object ThanksClick : PostDetailUiAction

    data object ThanksCancelClick : PostDetailUiAction

    data object CommentSubmitClick : PostDetailUiAction

    data object FeedClick : SideEffectOnly
}