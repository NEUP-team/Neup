package com.neup.presentation.ui.reaction.model

import com.neup.domain.feature.post.model.PostReactionBoard
import kotlin.time.Instant

data class ReactionUiModel(
    val id: Long,
    val kind: ReactionKind,
    val postId: Long,
    val subjectName: String,
    val authorNickname: String,
    val createdAt: Instant
)

fun PostReactionBoard.toUiModel(): ReactionUiModel? {
    val kind = when (ReactionType.from(type)) {
        ReactionType.THANKS -> ReactionKind.Thanks
        ReactionType.COMMENT -> ReactionKind.Comment(content ?: return null)
        ReactionType.UNKNOWN -> return null
    }

    return ReactionUiModel(
        id = id,
        kind = kind,
        postId = postId,
        subjectName = subjectName,
        authorNickname = author.nickname,
        createdAt = Instant.parse(createdAt)
    )
}