package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiAction {

    sealed interface SideEffectOnly : MyPageUiAction

    data class PostClick(val postId: Long) : SideEffectOnly

    data object PostsLoadMoreClick : MyPageUiAction

    data object BookmarksLoadMoreClick : MyPageUiAction
}