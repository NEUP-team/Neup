package com.neup.presentation.ui.mypage.myreports.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyReportBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class MyReportUiModelTest {
    private val commentReport = MyReportBoard(
        id = 9L,
        targetType = "COMMENT",
        postId = 7L,
        commentId = 12L,
        subjectName = "러닝",
        content = "이런 걸 왜 해요?",
        reason = "ABUSE",
        detail = null,
        status = "WAITING",
        isPostVisible = true,
        createdAt = "2027-01-02T00:00:00Z",
        decidedAt = null
    )
    private val postReport = commentReport.copy(
        targetType = "POST",
        commentId = null,
        content = null
    )

    @Test
    fun `댓글 신고는 댓글 번호와 내용까지 옮긴다`() {
        val expectedReport = MyReportUiModel(
            id = 9L,
            postId = 7L,
            target = MyReportTarget.Comment(
                commentId = 12L,
                subjectName = "러닝",
                content = "이런 걸 왜 해요?"
            ),
            reason = MyReportReason.ABUSE,
            status = MyReportStatus.WAITING,
            isTargetVisible = true,
            createdAt = Instant.parse("2027-01-02T00:00:00Z")
        )

        assertEquals(expectedReport, commentReport.toUiModel())
    }

    @Test
    fun `글 신고는 글을 열 수 있을 때만 볼 수 있다`() {
        val hiddenReport = postReport.copy(isPostVisible = false)
        val deletedReport = hiddenReport.copy(subjectName = null)

        assertEquals(MyReportTarget.Post("러닝"), postReport.toUiModel()?.target)
        assertEquals(true, postReport.toUiModel()?.isTargetVisible)
        assertEquals(MyReportTarget.Post("러닝"), hiddenReport.toUiModel()?.target)
        assertEquals(false, hiddenReport.toUiModel()?.isTargetVisible)
        assertEquals(MyReportTarget.Post(null), deletedReport.toUiModel()?.target)
    }

    @Test
    fun `댓글 신고는 글이 보여도 댓글 내용이 없으면 볼 수 없다`() {
        val hiddenReport = commentReport.copy(content = null)
        val hiddenPostReport = commentReport.copy(isPostVisible = false)

        assertEquals(false, hiddenReport.toUiModel()?.isTargetVisible)
        assertEquals(false, hiddenPostReport.toUiModel()?.isTargetVisible)
    }

    @Test
    fun `신고 이유와 처리 상태를 읽고 모르는 값이면 알 수 없음으로 둔다`() {
        val reasons = mapOf(
            "SUBJECT_BASHING" to MyReportReason.SUBJECT_BASHING,
            "ABUSE" to MyReportReason.ABUSE,
            "SPAM" to MyReportReason.SPAM,
            "SEXUAL" to MyReportReason.SEXUAL,
            "ILLEGAL" to MyReportReason.ILLEGAL,
            "PERSONAL_INFO" to MyReportReason.PERSONAL_INFO,
            "OTHER" to MyReportReason.OTHER,
            "NEW_REASON" to MyReportReason.UNKNOWN
        )
        val statuses = mapOf(
            "WAITING" to MyReportStatus.WAITING,
            "REMOVED" to MyReportStatus.REMOVED,
            "KEPT" to MyReportStatus.KEPT,
            "NEW_STATUS" to MyReportStatus.UNKNOWN
        )

        reasons.forEach { (value, reason) ->
            assertEquals(reason, commentReport.copy(reason = value).toUiModel()?.reason)
        }
        statuses.forEach { (value, status) ->
            assertEquals(status, commentReport.copy(status = value).toUiModel()?.status)
        }
    }

    @Test
    fun `모르는 종류와 댓글 번호가 없는 댓글 신고는 빼고 나머지 목록은 보여 준다`() {
        val unknownReport = commentReport.copy(id = 8L, targetType = "USER")
        val brokenReport = commentReport.copy(id = 7L, commentId = null)

        val page = CursorPageBoard(
            items = listOf(commentReport, unknownReport, brokenReport),
            nextCursor = "7"
        ).toUiModel()

        assertNull(unknownReport.toUiModel())
        assertEquals(listOf(9L), page.items.map { it.id })
        assertEquals("7", page.nextCursor)
    }
}