package com.neup.domain.feature.user.repository

import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard

interface UserRepository {
    suspend fun getMyInfo(): Result<UserBoard>

    suspend fun getLoginUser(): Result<LoginUserBoard>

    suspend fun updateMyInfo(user: UserUpdateBoard): Result<UserBoard>

    suspend fun updateMyConsent(consent: ConsentUpdateBoard): Result<ConsentBoard>

    suspend fun withdraw(): Result<Unit>
}