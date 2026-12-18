package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class FeedUiState(
    val loadState: FeedLoadState = FeedLoadState.Loading,
    val selectedCategory: PostCategory? = null,
    val selectedHook: PostHook? = null
)