package com.neup.domain.feature.user.model

data class UserBoard(
    val id: Long,
    val nickname: String?,
    val isNicknameConfirmed: Boolean
)

data class UserUpdateBoard(val nickname: String)