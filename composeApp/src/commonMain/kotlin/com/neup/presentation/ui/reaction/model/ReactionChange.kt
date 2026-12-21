package com.neup.presentation.ui.reaction.model

sealed interface ReactionChange {

    data object ReactionsSeen : ReactionChange
}