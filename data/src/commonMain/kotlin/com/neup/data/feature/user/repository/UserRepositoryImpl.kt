package com.neup.data.feature.user.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.apiCall
import com.neup.data.feature.user.api.UserApi
import com.neup.data.feature.user.model.toDataModel
import com.neup.data.feature.user.model.toDomainModel
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard
import com.neup.domain.feature.user.repository.UserRepository

class UserRepositoryImpl(
    private val userApi: UserApi,
    private val accessTokenManager: AccessTokenManager
) : UserRepository {
    override suspend fun getMyInfo(): Result<UserBoard> =
        apiCall("내 정보를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.getMyInfo(accessToken).toDomainModel()
            }
        }

    override suspend fun updateMyInfo(user: UserUpdateBoard): Result<UserBoard> =
        apiCall("내 정보를 고치지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.updateMyInfo(accessToken, user.toDataModel()).toDomainModel()
            }
        }

    override suspend fun withdraw(): Result<Unit> =
        apiCall("탈퇴하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken -> userApi.withdraw(accessToken) }
            accessTokenManager.discardLogin { }
        }
}