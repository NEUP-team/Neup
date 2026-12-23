package com.neup.presentation.ui.feed.relatedposts.model

sealed interface RelatedPostsUiAction {

    sealed interface SideEffectOnly : RelatedPostsUiAction

    data object BackClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object FeedClick : SideEffectOnly

    data object EndReach : RelatedPostsUiAction

    data object LoadMoreClick : RelatedPostsUiAction
}