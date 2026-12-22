package com.neup.presentation.ui.feed.relatedposts.model

sealed interface RelatedPostsUiAction {

    data object BackClick : RelatedPostsUiAction

    data class PostClick(val postId: Long) : RelatedPostsUiAction

    data object FeedClick : RelatedPostsUiAction
}