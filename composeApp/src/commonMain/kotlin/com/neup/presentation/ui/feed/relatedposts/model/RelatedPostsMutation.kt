package com.neup.presentation.ui.feed.relatedposts.model

import com.neup.presentation.ui.feed.model.PostUiModel

internal sealed interface RelatedPostsMutation {

    data class RelatedPostsLoaded(val posts: List<PostUiModel>) : RelatedPostsMutation

    data object RelatedPostsNotFound : RelatedPostsMutation

    data object RelatedPostsLoadFailed : RelatedPostsMutation

    data class PostThanksChanged(
        val postId: Long,
        val thanksCount: Int
    ) : RelatedPostsMutation
}