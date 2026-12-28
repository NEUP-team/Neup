package com.neup.presentation.ui.feed.model

sealed interface FeedUiEvent {

    data class NavigateToPostDetail(val postId: Long) : FeedUiEvent

    data object ShowLoginGuide : FeedUiEvent

    data object ShowLoadFailedSnackbar : FeedUiEvent

    data object ShowTooManyRequestsSnackbar : FeedUiEvent

    data object ShowActionFailedSnackbar : FeedUiEvent

    data object ShowBookmarkFailedSnackbar : FeedUiEvent
}