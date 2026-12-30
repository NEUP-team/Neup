package com.neup.data.feature.user.model

import com.neup.domain.feature.user.model.AnalyticsConsentUpdateBoard
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class UserResponse(
    val id: Long,
    val nickname: String?,
    val isNicknameConfirmed: Boolean,
    val nicknameChangeableAt: String?
)

@Serializable
internal data class UserUpdateRequest(val nickname: String)

@Serializable
internal data class ConsentResponse(
    val termsVersion: Int,
    val isRequired: Boolean,
    val termsAgreedAt: String?,
    val isAnalyticsAgreed: Boolean
)

@Serializable
internal data class ConsentUpdateRequest(
    val termsVersion: Int,
    val isOver14: Boolean,
    val isTermsAgreed: Boolean,
    val isAnalyticsAgreed: Boolean
)

@Serializable
internal data class AnalyticsConsentUpdateRequest(val isAgreed: Boolean)

@Serializable
internal data class SanctionResponse(
    val writeSuspendedUntil: String?,
    val writeSuspensionReason: String?,
    val violatedRule: String?
)

internal fun UserResponse.toDomainModel(): UserBoard =
    UserBoard(
        id = id,
        nickname = nickname,
        isNicknameConfirmed = isNicknameConfirmed,
        nicknameChangeableAt = nicknameChangeableAt
    )

internal fun UserUpdateBoard.toDataModel(): UserUpdateRequest =
    UserUpdateRequest(nickname = nickname)

internal fun ConsentResponse.toDomainModel(): ConsentBoard =
    ConsentBoard(
        termsVersion = termsVersion,
        isRequired = isRequired,
        termsAgreedAt = termsAgreedAt,
        isAnalyticsAgreed = isAnalyticsAgreed
    )

internal fun ConsentUpdateBoard.toDataModel(): ConsentUpdateRequest =
    ConsentUpdateRequest(
        termsVersion = termsVersion,
        isOver14 = isOver14,
        isTermsAgreed = isTermsAgreed,
        isAnalyticsAgreed = isAnalyticsAgreed
    )

internal fun AnalyticsConsentUpdateBoard.toDataModel(): AnalyticsConsentUpdateRequest =
    AnalyticsConsentUpdateRequest(isAgreed = isAgreed)

internal fun SanctionResponse.toDomainModel(): SanctionBoard =
    SanctionBoard(
        writeSuspendedUntil = writeSuspendedUntil,
        writeSuspensionReason = writeSuspensionReason,
        violatedRule = violatedRule
    )