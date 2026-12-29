package com.neup.data.feature.user.model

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

internal fun UserResponse.toDomainModel(): UserBoard =
    UserBoard(
        id = id,
        nickname = nickname,
        isNicknameConfirmed = isNicknameConfirmed,
        nicknameChangeableAt = nicknameChangeableAt
    )

internal fun UserUpdateBoard.toDataModel(): UserUpdateRequest =
    UserUpdateRequest(nickname = nickname)