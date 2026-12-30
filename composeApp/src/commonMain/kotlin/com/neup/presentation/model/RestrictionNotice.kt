package com.neup.presentation.model

import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.presentation.ui.model.ViolatedRule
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
    WRITE_SUSPENSION_ENDED,
    CONTENT_NOT_ALLOWED;

    val isAccountSuspended: Boolean
        get() = this == ACCOUNT_SUSPENDED || this == ACCOUNT_SUSPENDED_IN_USE
}

internal fun SanctionBoard.toRestrictionNotice(now: Instant): RestrictionNotice {
    val suspendedUntil = writeSuspendedUntil?.let { Instant.parse(it) }?.takeIf { it > now }
        ?: return RestrictionNotice(RestrictionType.WRITE_SUSPENSION_ENDED)

    return RestrictionNotice(
        type = RestrictionType.WRITE_SUSPENDED,
        violatedRule = ViolatedRule.from(violatedRule),
        writeSuspendedUntil = suspendedUntil
    )
}