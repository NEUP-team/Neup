package com.neup.presentation.ui.feed.relatedposts

import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsMutation
import com.neup.presentation.ui.feed.relatedposts.model.RelatedPostsUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded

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

        is RelatedPostsMutation.PostThanksChanged -> {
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