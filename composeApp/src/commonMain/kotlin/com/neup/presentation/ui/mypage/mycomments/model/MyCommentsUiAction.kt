package com.neup.presentation.ui.mypage.mycomments.model

sealed interface MyCommentsUiAction {

    sealed interface StateOnly : MyCommentsUiAction

    sealed interface SideEffectOnly : MyCommentsUiAction

    data object BackClick : SideEffectOnly

    data class CommentClick(val comment: MyCommentUiModel) : SideEffectOnly

    data class CommentDeleteClick(val comment: MyCommentUiModel) : StateOnly

    data object EndReach : MyCommentsUiAction

    data object LoadMoreClick : MyCommentsUiAction

    data object CommentDeleteConfirm : MyCommentsUiAction

    data object CommentDeleteDismiss : StateOnly
}