package com.neup.presentation.model

import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.presentation.ui.model.ViolatedRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class RestrictionNoticeTest {
    private val now = Instant.parse("2026-12-30T00:00:00Z")
    private val sanction = SanctionBoard(
        writeSuspendedUntil = "2027-01-05T04:00:00Z",
        writeSuspensionReason = "CONTENT_REMOVED",
        violatedRule = "SPAM"
    )

    @Test
    fun `쓰기 정지 중이면 이유와 풀리는 때를 담는다`() {
        val expectedNotice = RestrictionNotice(
            type = RestrictionType.WRITE_SUSPENDED,
            violatedRule = ViolatedRule.SPAM,
            writeSuspendedUntil = Instant.parse("2027-01-05T04:00:00Z")
        )

        assertEquals(expectedNotice, sanction.toRestrictionNotice(now, ViolatedRule.ABUSE))
    }

    @Test
    fun `이유가 없거나 모르는 이유여도 풀리는 때는 담는다`() {
        listOf(null, "NEW_RULE").forEach { rule ->
            val notice = sanction.copy(violatedRule = rule)
                .toRestrictionNotice(now, ViolatedRule.ABUSE)

            assertEquals(RestrictionType.WRITE_SUSPENDED, notice.type)
            assertEquals(ViolatedRule.UNKNOWN, notice.violatedRule)
            assertEquals(Instant.parse("2027-01-05T04:00:00Z"), notice.writeSuspendedUntil)
        }
    }

    @Test
    fun `정지가 없거나 풀리는 때가 됐으면 끝난 것으로 보고 새 소식의 이유를 담는다`() {
        val endedNotice = RestrictionNotice(
            type = RestrictionType.WRITE_SUSPENSION_ENDED,
            violatedRule = ViolatedRule.ABUSE
        )

        listOf(null, "2026-12-29T23:59:59Z", "2026-12-30T00:00:00Z").forEach { until ->
            val notice = sanction.copy(writeSuspendedUntil = until)
                .toRestrictionNotice(now, ViolatedRule.ABUSE)

            assertEquals(endedNotice, notice)
        }
    }

    @Test
    fun `여러 번 막혀서 받은 정지만 따로 나눈다`() {
        val types = mapOf(
            "REPEATED_BLOCK" to RestrictionType.WRITE_SUSPENDED_BY_BLOCK,
            "CONTENT_REMOVED" to RestrictionType.WRITE_SUSPENDED,
            "NEW_REASON" to RestrictionType.WRITE_SUSPENDED,
            null to RestrictionType.WRITE_SUSPENDED
        )

        types.forEach { (reason, type) ->
            val notice = sanction.copy(writeSuspensionReason = reason).toRestrictionNotice(now)

            assertEquals(type, notice.type)
            assertEquals(Instant.parse("2027-01-05T04:00:00Z"), notice.writeSuspendedUntil)
        }
    }

    @Test
    fun `쓰기 정지는 끝난 것을 빼고 두 종류뿐이다`() {
        val suspendedTypes = RestrictionType.entries.filter { type -> type.isWriteSuspended }

        assertEquals(
            listOf(RestrictionType.WRITE_SUSPENDED, RestrictionType.WRITE_SUSPENDED_BY_BLOCK),
            suspendedTypes
        )
    }

    @Test
    fun `이용 정지는 두 종류뿐이다`() {
        val suspendedTypes = RestrictionType.entries.filter { type -> type.isAccountSuspended }

        assertEquals(
            listOf(RestrictionType.ACCOUNT_SUSPENDED, RestrictionType.ACCOUNT_SUSPENDED_IN_USE),
            suspendedTypes
        )
    }

    @Test
    fun `하루 한도만 이의를 제기할 수 없다`() {
        val unappealableTypes = RestrictionType.entries.filterNot { type -> type.isAppealable }

        assertEquals(
            listOf(RestrictionType.POST_DAILY_LIMIT, RestrictionType.COMMENT_DAILY_LIMIT),
            unappealableTypes
        )
    }
}