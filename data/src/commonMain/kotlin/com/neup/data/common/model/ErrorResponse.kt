package com.neup.data.common.model

import kotlinx.serialization.Serializable

@Serializable
internal data class ErrorResponse(
    val code: String,
    val message: String
)