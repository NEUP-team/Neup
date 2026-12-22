package com.neup.presentation.ui.reaction.model

internal sealed interface ReactionMutation {

    data class ReactionsLoaded(val reactions: List<ReactionUiModel>) : ReactionMutation

    data object ReactionsLoadFailed : ReactionMutation

    data class PostUpdated(
        val postId: Long,
        val subjectName: String
    ) : ReactionMutation

    data class PostDeleted(val postId: Long) : ReactionMutation
}