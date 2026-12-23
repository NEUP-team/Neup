package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface MyPageMutation {

    data class MyPageLoaded(val data: MyPageData) : MyPageMutation

    data object MyPageLoadFailed : MyPageMutation

    data class BookmarkChanged(val post: PostDetailUiModel) : MyPageMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPageMutation

    data class PostDeleted(
        val postId: Long,
        val thanksCount: Int
    ) : MyPageMutation
}