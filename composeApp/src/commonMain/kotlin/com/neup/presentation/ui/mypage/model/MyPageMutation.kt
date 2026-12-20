package com.neup.presentation.ui.mypage.model

internal sealed interface MyPageMutation {

    data class MyPostsLoaded(val posts: List<MyPostUiModel>) : MyPageMutation

    data object MyPostsLoadFailed : MyPageMutation
}