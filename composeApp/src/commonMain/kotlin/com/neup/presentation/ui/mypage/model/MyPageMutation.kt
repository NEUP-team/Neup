package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface MyPageMutation {

    data class MyPageLoaded(val page: MyPagePage) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class BookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : MyPageMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPageMutation

    data class PostDeleted(val postId: Long) : MyPageMutation
}