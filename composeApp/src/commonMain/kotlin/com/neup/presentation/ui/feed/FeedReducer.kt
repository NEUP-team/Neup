package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiState

internal fun reduce(state: FeedUiState, mutation: FeedMutation): FeedUiState =
    when (mutation) {
        is FeedMutation.PostsLoaded -> state.copy(isLoading = false, posts = mutation.posts)

        FeedMutation.PostsLoadFailed -> state.copy(isLoading = false, posts = null)
    }