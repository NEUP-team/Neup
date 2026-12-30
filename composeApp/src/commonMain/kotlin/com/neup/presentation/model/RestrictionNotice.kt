package com.neup.presentation.model

import com.neup.presentation.ui.model.ViolatedRule

data class RestrictionNotice(
    val type: RestrictionType,
    val violatedRule: ViolatedRule = ViolatedRule.UNKNOWN
)

enum class RestrictionType {
    ACCOUNT_SUSPENDED,
    ACCOUNT_SUSPENDED_IN_USE;

    val isAccountSuspended: Boolean
        get() = this == ACCOUNT_SUSPENDED || this == ACCOUNT_SUSPENDED_IN_USE
}