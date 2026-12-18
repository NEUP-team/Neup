package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: FeedUiState, action: FeedUiAction): FeedUiState =
    when (action) {
        is FeedUiAction.SideEffectOnly -> state

        is FeedUiAction.CategoryClick -> {
            val selectedCategory =
                if (action.category == state.selectedCategory) null else action.category
            state.copy(loadState = LoadState.Loading, selectedCategory = selectedCategory)
        }

        is FeedUiAction.HookClick -> {
            val selectedHook = if (action.hook == state.selectedHook) null else action.hook
            state.copy(loadState = LoadState.Loading, selectedHook = selectedHook)
        }

        FeedUiAction.ClearFiltersClick -> {
            state.copy(
                loadState = LoadState.Loading,
                selectedCategory = null,
                selectedHook = null
            )
        }
    }

internal fun reduce(state: FeedUiState, mutation: FeedMutation): FeedUiState =
    when (mutation) {
        is FeedMutation.PostsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.posts))
        }

        FeedMutation.PostsLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }

        is FeedMutation.PostThanksChanged -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.map { post ->
                    if (post.id == mutation.postId) {
                        post.copy(thanksCount = mutation.thanksCount)
                    } else {
                        post
                    }
                }
            }
            state.copy(loadState = loadState)
        }
    }