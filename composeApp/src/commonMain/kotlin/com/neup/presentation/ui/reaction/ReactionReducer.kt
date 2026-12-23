package com.neup.presentation.ui.reaction

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.reaction.model.ReactionMutation
import com.neup.presentation.ui.reaction.model.ReactionUiAction
import com.neup.presentation.ui.reaction.model.ReactionUiState

internal fun reduce(state: ReactionUiState, action: ReactionUiAction): ReactionUiState =
    when (action) {
        is ReactionUiAction.ReactionClick -> {
            val loadState = state.loadState.mapLoaded { reactions ->
                val updatedReactions = reactions.items.map { reaction ->
                    val isClicked = reaction.id == action.reactionId
                    if (isClicked) reaction.copy(isRead = true) else reaction
                }
                reactions.copy(items = updatedReactions)
            }
            state.copy(loadState = loadState)
        }

        ReactionUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        ReactionUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: ReactionUiState, mutation: ReactionMutation): ReactionUiState =
    when (mutation) {
        is ReactionMutation.ReactionsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.reactions))
        }

        ReactionMutation.ReactionsLoadFailed -> state.copy(loadState = LoadState.Failed)

        is ReactionMutation.NextReactionsLoaded -> {
            val loadState = state.loadState.mapLoaded { reactions ->
                reactions.append(mutation.reactions) { reaction -> reaction.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        ReactionMutation.NextReactionsLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is ReactionMutation.PostUpdated -> {
            val loadState = state.loadState.mapLoaded { reactions ->
                val updatedReactions = reactions.items.map { reaction ->
                    if (reaction.postId == mutation.postId) {
                        reaction.copy(subjectName = mutation.subjectName)
                    } else {
                        reaction
                    }
                }
                reactions.copy(items = updatedReactions)
            }
            state.copy(loadState = loadState)
        }

        is ReactionMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { reactions ->
                val remainingReactions = reactions.items.filter { reaction ->
                    reaction.postId != mutation.postId
                }
                reactions.copy(items = remainingReactions)
            }
            state.copy(loadState = loadState)
        }
    }