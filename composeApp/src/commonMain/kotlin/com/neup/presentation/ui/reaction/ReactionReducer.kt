package com.neup.presentation.ui.reaction

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.reaction.model.ReactionMutation
import com.neup.presentation.ui.reaction.model.ReactionUiState

internal fun reduce(state: ReactionUiState, mutation: ReactionMutation): ReactionUiState =
    when (mutation) {
        is ReactionMutation.ReactionsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.reactions))
        }

        ReactionMutation.ReactionsLoadFailed -> state.copy(loadState = LoadState.Failed)
    }