package com.neup.domain.feature.user.repository

import com.neup.domain.feature.user.model.UserBoard

interface UserRepository {
    suspend fun getMyInfo(): Result<UserBoard>
}