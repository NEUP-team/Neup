package com.neup.presentation.ui.reaction.model

sealed interface ReactionUiAction {

    data class ReactionClick(val reactionId: Long, val postId: Long) : ReactionUiAction
}