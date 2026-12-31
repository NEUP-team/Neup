package com.neup.domain.feature.user.model

data class UserBoard(
    val id: Long,
    val nickname: String?,
    val isNicknameConfirmed: Boolean,
    val nicknameChangeableAt: String?
)

data class UserUpdateBoard(val nickname: String)

data class ConsentBoard(
    val termsVersion: Int,
    val isRequired: Boolean,
    val termsAgreedAt: String?,
    val isAnalyticsAgreed: Boolean
)

data class ConsentUpdateBoard(
    val termsVersion: Int,
    val isOver14: Boolean,
    val isTermsAgreed: Boolean,
    val isAnalyticsAgreed: Boolean
)

data class AnalyticsConsentUpdateBoard(val isAgreed: Boolean)

data class SanctionBoard(
    val writeSuspendedUntil: String?,
    val writeSuspensionReason: String?,
    val violatedRule: String?
)

data class LoginUserBoard(
    val user: UserBoard,
    val consent: ConsentBoard
)