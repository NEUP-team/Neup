package com.neup.presentation.ui.reaction.model

sealed interface ReactionUiAction {

    data class ReactionClick(val reactionId: Long) : ReactionUiAction

    data object EndReach : ReactionUiAction

    data object LoadMoreClick : ReactionUiAction
}