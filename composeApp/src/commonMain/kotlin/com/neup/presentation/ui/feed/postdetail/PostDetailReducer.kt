package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.model.LoadState

internal fun reduce(state: PostDetailUiState, mutation: PostDetailMutation): PostDetailUiState =
    when (mutation) {
        is PostDetailMutation.PostDetailLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.post))
        }

        PostDetailMutation.PostDetailNotFound -> {
            state.copy(loadState = LoadState.NotFound)
        }

        PostDetailMutation.PostDetailLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }
    }