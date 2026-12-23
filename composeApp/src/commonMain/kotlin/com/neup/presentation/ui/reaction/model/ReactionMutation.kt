package com.neup.presentation.ui.reaction.model

import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface ReactionMutation {

    data class ReactionsLoaded(
        val reactions: CursorPageUiModel<ReactionUiModel>
    ) : ReactionMutation

    data object ReactionsLoadFailed : ReactionMutation

    data class NextReactionsLoaded(
        val reactions: CursorPageUiModel<ReactionUiModel>
    ) : ReactionMutation

    data object NextReactionsLoadFailed : ReactionMutation

    data class PostUpdated(
        val postId: Long,
        val subjectName: String
    ) : ReactionMutation

    data class PostDeleted(val postId: Long) : ReactionMutation
}