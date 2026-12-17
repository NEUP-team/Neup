package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

data class FeedUiState(
    val isLoading: Boolean = true,
    val selectedCategory: PostCategory? = null,
    val selectedHook: PostHook? = null,
    val isListLoading: Boolean = false,
    val posts: List<PostUiModel>? = null
)