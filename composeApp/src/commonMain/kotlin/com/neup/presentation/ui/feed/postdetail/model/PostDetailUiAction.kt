package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailUiAction {

    sealed interface StateOnly : PostDetailUiAction

    sealed interface SideEffectOnly : PostDetailUiAction

    data object BackClick : SideEffectOnly

    data class StarterLinkClick(val url: String) : SideEffectOnly

    data object ThanksClick : PostDetailUiAction

    data object ThanksCancelClick : PostDetailUiAction

    data object BookmarkClick : PostDetailUiAction

    data object BookmarkCancelClick : PostDetailUiAction

    data object EditClick : SideEffectOnly

    data object CommentSubmitClick : PostDetailUiAction

    data class CommentDeleteClick(val commentId: Long) : StateOnly

    data object FeedClick : SideEffectOnly

    data object CommentDeleteConfirm : PostDetailUiAction

    data object CommentDeleteDismiss : StateOnly
}