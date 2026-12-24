package com.neup.data.feature.auth.model

import kotlinx.serialization.Serializable

@Serializable
internal data class AccessTokenResponse(
    val accessToken: String,
    val expiresAt: String
)