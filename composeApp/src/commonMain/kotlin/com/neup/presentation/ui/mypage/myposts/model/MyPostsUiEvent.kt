package com.neup.presentation.ui.mypage.myposts.model

sealed interface MyPostsUiEvent {

    data object NavigateBack : MyPostsUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyPostsUiEvent

    data object ShowLoadFailedSnackbar : MyPostsUiEvent
}