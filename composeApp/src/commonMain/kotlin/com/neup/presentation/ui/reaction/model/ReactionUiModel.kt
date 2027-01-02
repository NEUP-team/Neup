package com.neup.presentation.ui.reaction.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.ViolatedRule
import kotlin.time.Instant

data class ReactionUiModel(
    val id: Long,
    val kind: ReactionKind,
    val postId: Long,
    val subjectName: String,
    val authorNickname: String,
    val violatedRule: ViolatedRule,
    val isRead: Boolean,
    val createdAt: Instant
)

fun PostReactionBoard.toUiModel(): ReactionUiModel? {
    val kind = when (ReactionType.from(type)) {
        ReactionType.THANKS -> ReactionKind.Thanks
        ReactionType.COMMENT -> ReactionKind.Comment(content ?: return null)
        ReactionType.POST_HIDDEN -> ReactionKind.PostHidden
        ReactionType.POST_RESTORED -> ReactionKind.PostRestored
        ReactionType.COMMENT_HIDDEN -> ReactionKind.CommentHidden(content ?: return null)
        ReactionType.COMMENT_RESTORED -> ReactionKind.CommentRestored(content ?: return null)
        ReactionType.WARNED -> ReactionKind.Warned(content)
        ReactionType.WRITE_SUSPENDED -> ReactionKind.WriteSuspended(content)
        ReactionType.POST_REPORT_REMOVED -> ReactionKind.PostReportRemoved
        ReactionType.POST_REPORT_KEPT -> ReactionKind.PostReportKept
        ReactionType.COMMENT_REPORT_REMOVED -> ReactionKind.CommentReportRemoved
        ReactionType.COMMENT_REPORT_KEPT -> ReactionKind.CommentReportKept
        ReactionType.UNKNOWN -> return null
    }

    return ReactionUiModel(
        id = id,
        kind = kind,
        postId = postId,
        subjectName = subjectName,
        authorNickname = author.nickname,
        violatedRule = ViolatedRule.from(violatedRule),
        isRead = isRead,
        createdAt = Instant.parse(createdAt)
    )
}

fun CursorPageBoard<PostReactionBoard>.toUiModel(): CursorPageUiModel<ReactionUiModel> =
    CursorPageUiModel(
        items = items.mapNotNull { it.toUiModel() },
        nextCursor = nextCursor
    )