package com.neup.domain.feature.auth.repository

import com.neup.domain.feature.auth.model.SignupBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard

interface AuthRepository {
    fun hasLoginRecord(): Boolean

    suspend fun getSignup(): Result<SignupBoard>

    suspend fun signUp(consent: ConsentUpdateBoard): Result<Unit>

    suspend fun logout(): Result<Unit>
}