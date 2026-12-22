package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel

internal sealed interface FeedMutation {

    data class PostsLoaded(val posts: List<PostUiModel>) : FeedMutation

    data object PostsLoadFailed : FeedMutation

    data class PostThanksChanged(
        val postId: Long,
        val thanksCount: Int
    ) : FeedMutation

    data class PostUpdated(val post: PostDetailUiModel) : FeedMutation

    data class PostDeleted(val postId: Long) : FeedMutation
}