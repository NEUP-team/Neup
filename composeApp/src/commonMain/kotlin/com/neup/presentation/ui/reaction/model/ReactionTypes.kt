package com.neup.presentation.ui.reaction.model

enum class ReactionType {
    THANKS,
    COMMENT,
    UNKNOWN;

    companion object {
        fun from(value: String): ReactionType = entries.find { it.name == value } ?: UNKNOWN
    }
}

sealed interface ReactionKind {

    data object Thanks : ReactionKind

    data class Comment(val content: String) : ReactionKind
}