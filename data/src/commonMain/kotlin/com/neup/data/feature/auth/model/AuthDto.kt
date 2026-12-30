package com.neup.data.feature.auth.model

import com.neup.domain.feature.auth.model.SignupBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class SignupResponse(val termsVersion: Int)

@Serializable
internal data class AccessTokenResponse(
    val accessToken: String,
    val expiresAt: String
)

internal fun SignupResponse.toDomainModel(): SignupBoard = SignupBoard(termsVersion = termsVersion)