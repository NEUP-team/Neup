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

        is FeedMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val isCategoryMatched =
                state.selectedCategory == null || updatedPost.category == state.selectedCategory
            val isHookMatched =
                state.selectedHook == null || state.selectedHook in updatedPost.hooks
            val isFilterMatched = isCategoryMatched && isHookMatched
            val loadState = state.loadState.mapLoaded { posts ->
                posts
                    .filter { post -> post.id != updatedPost.id || isFilterMatched }
                    .map { post ->
                        if (post.id == updatedPost.id) {
                            post.copy(
                                subjectName = updatedPost.subjectName,
                                category = updatedPost.category,
                                reason = updatedPost.reason,
                                hooks = updatedPost.hooks
                            )
                        } else {
                            post
                        }
                    }
            }
            state.copy(loadState = loadState)
        }

        is FeedMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.filter { post -> post.id != mutation.postId }
            }
            state.copy(loadState = loadState)
        }
    }