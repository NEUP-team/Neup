package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.FeedLoadState
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiState

internal fun reduce(state: FeedUiState, action: FeedUiAction): FeedUiState =
    when (action) {
        is FeedUiAction.SideEffectOnly -> state

        is FeedUiAction.CategoryClick -> {
            val selectedCategory =
                if (action.category == state.selectedCategory) null else action.category
            state.copy(loadState = FeedLoadState.Loading, selectedCategory = selectedCategory)
        }

        is FeedUiAction.HookClick -> {
            val selectedHook = if (action.hook == state.selectedHook) null else action.hook
            state.copy(loadState = FeedLoadState.Loading, selectedHook = selectedHook)
        }

        FeedUiAction.ClearFiltersClick -> {
            state.copy(
                loadState = FeedLoadState.Loading,
                selectedCategory = null,
                selectedHook = null
            )
        }
    }

internal fun reduce(state: FeedUiState, mutation: FeedMutation): FeedUiState =
    when (mutation) {
        is FeedMutation.PostsLoaded -> {
            state.copy(loadState = FeedLoadState.Loaded(mutation.posts))
        }

        FeedMutation.PostsLoadFailed -> {
            state.copy(loadState = FeedLoadState.Failed)
        }
    }