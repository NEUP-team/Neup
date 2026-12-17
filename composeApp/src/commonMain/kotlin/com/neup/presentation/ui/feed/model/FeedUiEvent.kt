package com.neup.presentation.ui.feed.model

sealed interface FeedUiEvent {

    data object ShowLoadFailedSnackbar : FeedUiEvent
}