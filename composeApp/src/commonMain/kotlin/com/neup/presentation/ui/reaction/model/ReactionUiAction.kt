package com.neup.presentation.ui.reaction.model

sealed interface ReactionUiAction {

    data class ReactionClick(val postId: Long) : ReactionUiAction
}