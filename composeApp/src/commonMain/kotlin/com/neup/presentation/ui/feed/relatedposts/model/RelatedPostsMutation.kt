package com.neup.presentation.ui.feed.relatedposts.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface RelatedPostsMutation {

    data class RelatedPostsLoaded(
        val posts: CursorPageUiModel<PostUiModel>
    ) : RelatedPostsMutation

    data object RelatedPostsNotFound : RelatedPostsMutation

    data object RelatedPostsLoadFailed : RelatedPostsMutation

    data class NextRelatedPostsLoaded(
        val posts: CursorPageUiModel<PostUiModel>
    ) : RelatedPostsMutation

    data object NextRelatedPostsLoadFailed : RelatedPostsMutation

    data class PostThanksChanged(
        val postId: Long,
        val thanksCount: Int
    ) : RelatedPostsMutation
}