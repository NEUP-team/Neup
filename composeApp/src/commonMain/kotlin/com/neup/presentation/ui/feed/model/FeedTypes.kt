package com.neup.presentation.ui.feed.model

sealed interface FeedLoadState {

    data object Loading : FeedLoadState

    data class Loaded(val posts: List<PostUiModel>) : FeedLoadState

    data object Failed : FeedLoadState
}