package com.neup.presentation.ui.mypage.mybookmarks.model

sealed interface MyBookmarksUiAction {

    sealed interface SideEffectOnly : MyBookmarksUiAction

    data object BackClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object EndReach : MyBookmarksUiAction

    data object LoadMoreClick : MyBookmarksUiAction
}