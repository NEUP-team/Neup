package com.neup.presentation.ui.feed.relatedposts

import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsMutation
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiAction
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: RelatedPostsUiState, action: RelatedPostsUiAction): RelatedPostsUiState =
    when (action) {
        is RelatedPostsUiAction.SideEffectOnly -> state

        RelatedPostsUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        RelatedPostsUiAction.MoreClick -> {
            if (state.isMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(
    state: RelatedPostsUiState,
    mutation: RelatedPostsMutation
): RelatedPostsUiState =
    when (mutation) {
        is RelatedPostsMutation.RelatedPostsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.posts))
        }

        RelatedPostsMutation.RelatedPostsNotFound -> {
            state.copy(loadState = LoadState.NotFound)
        }

        RelatedPostsMutation.RelatedPostsLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }

        is RelatedPostsMutation.NextRelatedPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.append(mutation.posts) { post -> post.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        RelatedPostsMutation.NextRelatedPostsLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is RelatedPostsMutation.PostThanksChanged -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.copy(
                    items = posts.items.map { post ->
                        if (post.id == mutation.postId) {
                            post.copy(thanksCount = mutation.thanksCount)
                        } else {
                            post
                        }
                    }
                )
            }
            state.copy(loadState = loadState)
        }
    }