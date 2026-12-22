package com.neup.presentation.ui.feed.relatedposts.model

sealed interface RelatedPostsUiEvent {

    data class NavigateBackToPostDetail(val postId: Long) : RelatedPostsUiEvent

    data class NavigateToPostDetail(val postId: Long) : RelatedPostsUiEvent

    data object NavigateToFeed : RelatedPostsUiEvent

    data object ShowLoadFailedSnackbar : RelatedPostsUiEvent
}