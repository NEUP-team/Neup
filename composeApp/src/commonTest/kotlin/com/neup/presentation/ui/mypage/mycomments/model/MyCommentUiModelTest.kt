package com.neup.presentation.ui.mypage.mycomments.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyCommentBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

class MyCommentUiModelTest {
    @Test
    fun `서버가 준 순서와 숨겨진 상태를 그대로 옮긴다`() {
        val comment = MyCommentBoard(
            id = 9L,
            postId = 7L,
            subjectName = "러닝",
            category = "HOBBY",
            content = "저도 빠졌어요.",
            isHidden = false,
            createdAt = "2026-12-30T00:00:00Z"
        )
        val hiddenComment = comment.copy(id = 8L, isHidden = true)

        val page = CursorPageBoard(
            items = listOf(comment, hiddenComment),
            nextCursor = "8"
        ).toUiModel()

        val expectedComment = MyCommentUiModel(
            id = 9L,
            postId = 7L,
            subjectName = "러닝",
            content = "저도 빠졌어요.",
            isHidden = false,
            createdAt = Instant.parse("2026-12-30T00:00:00Z")
        )
        assertEquals(
            listOf(expectedComment, expectedComment.copy(id = 8L, isHidden = true)),
            page.items
        )
        assertEquals("8", page.nextCursor)
    }

    @Test
    fun `쓴 댓글이 없으면 빈 목록이다`() {
        val page = CursorPageBoard<MyCommentBoard>(items = emptyList(), nextCursor = null)

        assertTrue(page.toUiModel().items.isEmpty())
    }
}