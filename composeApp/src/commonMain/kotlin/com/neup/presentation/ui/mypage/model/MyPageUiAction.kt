package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiAction {

    data object SettingsClick : MyPageUiAction

    data object ThanksViewAllClick : MyPageUiAction

    data object PostsViewAllClick : MyPageUiAction

    data class PostClick(val postId: Long) : MyPageUiAction

    data object BookmarksViewAllClick : MyPageUiAction

    data object CommentsViewAllClick : MyPageUiAction
}