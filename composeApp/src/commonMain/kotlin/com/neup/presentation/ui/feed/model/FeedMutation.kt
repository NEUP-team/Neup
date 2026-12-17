package com.neup.presentation.ui.feed.model

internal sealed interface FeedMutation {

    data class PostsLoaded(val posts: List<PostUiModel>) : FeedMutation

    data object PostsLoadFailed : FeedMutation
}