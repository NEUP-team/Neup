package com.neup.presentation.ui.reaction

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.reaction.model.ReactionMutation
import com.neup.presentation.ui.reaction.model.ReactionUiAction
import com.neup.presentation.ui.reaction.model.ReactionUiState

internal fun reduce(state: ReactionUiState, action: ReactionUiAction): ReactionUiState =
    when (action) {
        is ReactionUiAction.ReactionClick -> {
            state.copy(
                loadState = state.loadState.mapLoaded { reactions ->
                    reactions.map { reaction ->
                        val isClicked = reaction.id == action.reactionId
                        if (isClicked) reaction.copy(isRead = true) else reaction
                    }
                }
            )
        }
    }

internal fun reduce(state: ReactionUiState, mutation: ReactionMutation): ReactionUiState =
    when (mutation) {
        is ReactionMutation.ReactionsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.reactions))
        }

        ReactionMutation.ReactionsLoadFailed -> state.copy(loadState = LoadState.Failed)
    }