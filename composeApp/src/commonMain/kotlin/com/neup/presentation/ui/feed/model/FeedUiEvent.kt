package com.neup.presentation.ui.feed.model

sealed interface FeedUiEvent {

    data class NavigateToPostDetail(val postId: Long) : FeedUiEvent

    data object ShowLoadFailedSnackbar : FeedUiEvent
}