package com.neup.presentation.ui.mypage.model

internal sealed interface MyPageMutation {

    data class MyPageLoaded(val page: MyPagePage) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class BookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : MyPageMutation
}