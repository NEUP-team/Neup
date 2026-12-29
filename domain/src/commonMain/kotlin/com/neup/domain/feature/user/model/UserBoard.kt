package com.neup.domain.feature.user.model

data class UserBoard(
    val id: Long,
    val nickname: String?,
    val isNicknameConfirmed: Boolean,
    val nicknameChangeableAt: String?
)

data class UserUpdateBoard(val nickname: String)