package com.neup.data.feature.auth.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.apiCall
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.auth.model.toDomainModel
import com.neup.data.feature.user.model.toDataModel
import com.neup.domain.feature.auth.model.SignupBoard
import com.neup.domain.feature.auth.repository.AuthRepository
import com.neup.domain.feature.user.model.ConsentUpdateBoard

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val accessTokenManager: AccessTokenManager
) : AuthRepository {
    override fun hasLoginRecord(): Boolean = hasSavedLoginRecord()

    override suspend fun getSignup(): Result<SignupBoard> =
        apiCall("가입할 때 동의할 약관을 불러오지 못했습니다.") {
            authApi.getSignup().toDomainModel()
        }

    override suspend fun signUp(consent: ConsentUpdateBoard): Result<Unit> =
        apiCall("가입하지 못했습니다.") {
            accessTokenManager.startLogin { authApi.signUp(consent.toDataModel()) }
        }

    override suspend fun logout(): Result<Unit> =
        apiCall("로그아웃하지 못했습니다.") {
            accessTokenManager.discardLogin { authApi.logout() }
        }
}