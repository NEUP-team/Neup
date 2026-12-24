package com.neup.data.feature.auth.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.apiCall
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.domain.feature.auth.repository.AuthRepository

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val accessTokenManager: AccessTokenManager
) : AuthRepository {
    override fun hasLoginRecord(): Boolean = hasSavedLoginRecord()

    override suspend fun logout(): Result<Unit> =
        apiCall("로그아웃하지 못했습니다.") {
            accessTokenManager.discardLogin { authApi.logout() }
        }
}