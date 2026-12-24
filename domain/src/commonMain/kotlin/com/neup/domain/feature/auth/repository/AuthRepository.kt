package com.neup.domain.feature.auth.repository

interface AuthRepository {
    fun hasLoginRecord(): Boolean

    suspend fun logout(): Result<Unit>
}