package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiState

internal fun reduce(state: FeedUiState, action: FeedUiAction): FeedUiState =
    when (action) {
        is FeedUiAction.CategoryClick -> {
            val selectedCategory =
                if (action.category == state.selectedCategory) null else action.category
            state.copy(selectedCategory = selectedCategory, isListLoading = true)
        }

        is FeedUiAction.HookClick -> {
            val selectedHook = if (action.hook == state.selectedHook) null else action.hook
            state.copy(selectedHook = selectedHook, isListLoading = true)
        }

        FeedUiAction.ClearFiltersClick -> {
            state.copy(selectedCategory = null, selectedHook = null, isListLoading = true)
        }
    }

internal fun reduce(state: FeedUiState, mutation: FeedMutation): FeedUiState =
    when (mutation) {
        is FeedMutation.PostsLoaded -> {
            state.copy(isLoading = false, isListLoading = false, posts = mutation.posts)
        }

        FeedMutation.PostsLoadFailed -> {
            state.copy(isLoading = false, isListLoading = false, posts = null)
        }
    }