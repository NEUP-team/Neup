package com.neup.presentation.ui.feed.model

data class FeedUiState(
    val isLoading: Boolean = true,
    val posts: List<PostUiModel>? = null
)