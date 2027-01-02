package com.neup.presentation.ui.reaction.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.presentation.ui.model.ViolatedRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReactionUiModelTest {
    private val reaction = PostReactionBoard(
        id = 1L,
        type = "THANKS",
        postId = 7L,
        subjectName = "뜨개질",
        author = PostAuthorBoard(id = 2L, nickname = "서리"),
        content = null,
        violatedRule = null,
        isRead = false,
        createdAt = "2026-12-29T00:00:00Z"
    )

    @Test
    fun `새 소식 종류마다 알맞은 값으로 바꾼다`() {
        val kinds = mapOf(
            "THANKS" to ReactionKind.Thanks,
            "COMMENT" to ReactionKind.Comment("좋아요"),
            "POST_HIDDEN" to ReactionKind.PostHidden,
            "POST_RESTORED" to ReactionKind.PostRestored,
            "COMMENT_HIDDEN" to ReactionKind.CommentHidden("좋아요"),
            "COMMENT_RESTORED" to ReactionKind.CommentRestored("좋아요"),
            "WARNED" to ReactionKind.Warned("좋아요"),
            "WRITE_SUSPENDED" to ReactionKind.WriteSuspended("좋아요")
        )

        kinds.forEach { (type, kind) ->
            val board = reaction.copy(type = type, content = "좋아요")
            assertEquals(kind, board.toUiModel()?.kind)
        }
    }

    @Test
    fun `댓글 소식에 내용이 없으면 보여 주지 않는다`() {
        listOf("COMMENT", "COMMENT_HIDDEN", "COMMENT_RESTORED").forEach { type ->
            assertNull(reaction.copy(type = type).toUiModel(), message = type)
        }
    }

    @Test
    fun `모르는 소식은 빼고 나머지 목록은 보여 준다`() {
        val page = CursorPageBoard(
            items = listOf(reaction, reaction.copy(id = 2L, type = "NEW_TYPE")),
            nextCursor = "2"
        )

        val reactions = page.toUiModel()

        assertEquals(listOf(1L), reactions.items.map { it.id })
        assertEquals("2", reactions.nextCursor)
    }

    @Test
    fun `글 때문에 받은 안내와 쓰기 정지는 댓글 내용이 없어도 보여 준다`() {
        val warned = reaction.copy(type = "WARNED").toUiModel()
        val writeSuspended = reaction.copy(type = "WRITE_SUSPENDED").toUiModel()

        assertEquals(ReactionKind.Warned(null), warned?.kind)
        assertEquals(ReactionKind.WriteSuspended(null), writeSuspended?.kind)
    }

    @Test
    fun `신고 결과는 내용이 없어도 글과 댓글을 나눠 보여 준다`() {
        val kinds = mapOf(
            "POST_REPORT_REMOVED" to ReactionKind.PostReportRemoved,
            "POST_REPORT_KEPT" to ReactionKind.PostReportKept,
            "COMMENT_REPORT_REMOVED" to ReactionKind.CommentReportRemoved,
            "COMMENT_REPORT_KEPT" to ReactionKind.CommentReportKept
        )

        kinds.forEach { (type, kind) ->
            assertEquals(kind, reaction.copy(type = type).toUiModel()?.kind)
        }
    }

    @Test
    fun `어긴 규칙을 읽고 없거나 모르는 값이면 알 수 없음으로 둔다`() {
        val rules = mapOf(
            "SPAM" to ViolatedRule.SPAM,
            "NEW_RULE" to ViolatedRule.UNKNOWN,
            null to ViolatedRule.UNKNOWN
        )

        rules.forEach { (value, rule) ->
            val board = reaction.copy(type = "POST_HIDDEN", violatedRule = value)
            assertEquals(rule, board.toUiModel()?.violatedRule)
        }
    }
}