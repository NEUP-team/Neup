package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiAction {

    sealed interface SideEffectOnly : MyPageUiAction

    data object PostsViewAllClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object BookmarksLoadMoreClick : MyPageUiAction
}