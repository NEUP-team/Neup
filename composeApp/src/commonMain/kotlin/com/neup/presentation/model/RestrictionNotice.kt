package com.neup.presentation.model

import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.model.WriteSuspensionReason
import kotlin.time.Instant

data class RestrictionNotice(
    val type: RestrictionType,
    val violatedRule: ViolatedRule = ViolatedRule.UNKNOWN,
    val writeSuspendedUntil: Instant? = null
)

enum class RestrictionType {
    ACCOUNT_SUSPENDED,
    ACCOUNT_SUSPENDED_IN_USE,
    WRITE_SUSPENDED,
    WRITE_SUSPENDED_BY_BLOCK,
    WRITE_SUSPENSION_ENDED,
    CONTENT_NOT_ALLOWED,
    POST_DAILY_LIMIT,
    COMMENT_DAILY_LIMIT,
    POST_WARNED,
    COMMENT_WARNED,
    COMMENT_HIDDEN;

    val isAccountSuspended: Boolean
        get() = this == ACCOUNT_SUSPENDED || this == ACCOUNT_SUSPENDED_IN_USE

    val isWriteSuspended: Boolean
        get() = this == WRITE_SUSPENDED || this == WRITE_SUSPENDED_BY_BLOCK

    val isAppealable: Boolean
        get() = this != POST_DAILY_LIMIT && this != COMMENT_DAILY_LIMIT
}

internal fun SanctionBoard.toRestrictionNotice(
    now: Instant,
    endedRule: ViolatedRule = ViolatedRule.UNKNOWN
): RestrictionNotice {
    val suspendedUntil = writeSuspendedUntil?.let { Instant.parse(it) }?.takeIf { it > now }
        ?: return RestrictionNotice(RestrictionType.WRITE_SUSPENSION_ENDED, endedRule)

    val type = when (WriteSuspensionReason.from(writeSuspensionReason)) {
        WriteSuspensionReason.REPEATED_BLOCK -> RestrictionType.WRITE_SUSPENDED_BY_BLOCK

        WriteSuspensionReason.CONTENT_REMOVED,
        WriteSuspensionReason.UNKNOWN -> RestrictionType.WRITE_SUSPENDED
    }

    return RestrictionNotice(
        type = type,
        violatedRule = ViolatedRule.from(violatedRule),
        writeSuspendedUntil = suspendedUntil
    )
}