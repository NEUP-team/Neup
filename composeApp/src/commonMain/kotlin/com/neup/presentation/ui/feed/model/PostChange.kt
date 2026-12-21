package com.neup.presentation.ui.feed.model

sealed interface PostChange {

    data class ThanksChanged(
        val postId: Long,
        val thanksCount: Int
    ) : PostChange

    data class BookmarkChanged(
        val postId: Long,
        val isBookmarked: Boolean
    ) : PostChange
}