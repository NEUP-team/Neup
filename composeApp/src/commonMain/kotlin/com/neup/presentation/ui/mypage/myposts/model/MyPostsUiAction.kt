package com.neup.presentation.ui.mypage.myposts.model

sealed interface MyPostsUiAction {

    sealed interface SideEffectOnly : MyPostsUiAction

    data object BackClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object EndReach : MyPostsUiAction

    data object LoadMoreClick : MyPostsUiAction
}