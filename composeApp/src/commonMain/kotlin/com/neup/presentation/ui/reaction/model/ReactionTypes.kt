package com.neup.presentation.ui.reaction.model

enum class ReactionType {
    THANKS,
    COMMENT,
    POST_HIDDEN,
    POST_RESTORED,
    COMMENT_HIDDEN,
    COMMENT_RESTORED,
    UNKNOWN;

    companion object {
        fun from(value: String): ReactionType = entries.find { it.name == value } ?: UNKNOWN
    }
}

sealed interface ReactionKind {

    data object Thanks : ReactionKind

    data class Comment(val content: String) : ReactionKind

    data object PostHidden : ReactionKind

    data object PostRestored : ReactionKind

    data class CommentHidden(val content: String) : ReactionKind

    data class CommentRestored(val content: String) : ReactionKind
}