package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.ui.feed.postdetail.model.PostDetailLoadState
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState

internal fun reduce(state: PostDetailUiState, mutation: PostDetailMutation): PostDetailUiState =
    when (mutation) {
        is PostDetailMutation.PostDetailLoaded -> {
            state.copy(loadState = PostDetailLoadState.Loaded(mutation.post))
        }

        PostDetailMutation.PostDetailNotFound -> {
            state.copy(loadState = PostDetailLoadState.NotFound)
        }

        PostDetailMutation.PostDetailLoadFailed -> {
            state.copy(loadState = PostDetailLoadState.Failed)
        }
    }