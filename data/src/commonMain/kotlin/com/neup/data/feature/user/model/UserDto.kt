package com.neup.data.feature.user.model

import com.neup.domain.feature.user.model.UserBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class UserResponse(
    val id: Long,
    val nickname: String?
)

internal fun UserResponse.toDomainModel(): UserBoard =
    UserBoard(
        id = id,
        nickname = nickname
    )