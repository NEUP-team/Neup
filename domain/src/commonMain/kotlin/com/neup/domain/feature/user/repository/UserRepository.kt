package com.neup.domain.feature.user.repository

import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard

interface UserRepository {
    suspend fun getMyInfo(): Result<UserBoard>

    suspend fun updateMyInfo(user: UserUpdateBoard): Result<UserBoard>

    suspend fun withdraw(): Result<Unit>
}