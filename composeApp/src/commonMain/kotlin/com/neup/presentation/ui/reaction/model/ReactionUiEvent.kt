package com.neup.presentation.ui.reaction.model

sealed interface ReactionUiEvent {

    data class NavigateToPostDetail(val postId: Long) : ReactionUiEvent

    data object ShowLoadFailedSnackbar : ReactionUiEvent
}