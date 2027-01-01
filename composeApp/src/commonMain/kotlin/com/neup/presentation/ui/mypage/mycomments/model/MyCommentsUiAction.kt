package com.neup.presentation.ui.mypage.mycomments.model

sealed interface MyCommentsUiAction {

    sealed interface SideEffectOnly : MyCommentsUiAction

    data object BackClick : SideEffectOnly

    data class CommentClick(val postId: Long) : SideEffectOnly

    data object EndReach : MyCommentsUiAction

    data object LoadMoreClick : MyCommentsUiAction
}