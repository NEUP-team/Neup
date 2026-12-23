package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

sealed interface PostChange {

    data class ThanksChanged(
        val postId: Long,
        val thanksCount: Int
    ) : PostChange

    data class BookmarkChanged(val post: PostDetailUiModel) : PostChange

    data class Updated(val post: PostDetailUiModel) : PostChange

    data class Deleted(
        val postId: Long,
        val thanksCount: Int
    ) : PostChange
}