package com.neup.data.feature.user.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.apiCall
import com.neup.data.feature.user.api.UserApi
import com.neup.data.feature.user.model.toDataModel
import com.neup.data.feature.user.model.toDomainModel
import com.neup.domain.feature.user.model.AnalyticsConsentUpdateBoard
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard
import com.neup.domain.feature.user.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class UserRepositoryImpl(
    private val userApi: UserApi,
    private val accessTokenManager: AccessTokenManager
) : UserRepository {
    override suspend fun getLoginUser(): Result<LoginUserBoard> =
        apiCall("로그인한 사람의 정보를 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                coroutineScope {
                    val user = async { userApi.getMyInfo(accessToken) }
                    val consent = async { userApi.getMyConsent(accessToken) }

                    LoginUserBoard(
                        user = user.await().toDomainModel(),
                        consent = consent.await().toDomainModel()
                    )
                }
            }
        }

    override suspend fun updateMyInfo(user: UserUpdateBoard): Result<UserBoard> =
        apiCall("내 정보를 고치지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.updateMyInfo(accessToken, user.toDataModel()).toDomainModel()
            }
        }

    override suspend fun updateMyConsent(consent: ConsentUpdateBoard): Result<ConsentBoard> =
        apiCall("약관 동의를 저장하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.updateMyConsent(accessToken, consent.toDataModel()).toDomainModel()
            }
        }

    override suspend fun updateAnalyticsConsent(
        consent: AnalyticsConsentUpdateBoard
    ): Result<ConsentBoard> =
        apiCall("이용 기록 동의를 바꾸지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.updateAnalyticsConsent(accessToken, consent.toDataModel()).toDomainModel()
            }
        }

    override suspend fun getMySanction(): Result<SanctionBoard> =
        apiCall("내 이용 제한을 불러오지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken ->
                userApi.getMySanction(accessToken).toDomainModel()
            }
        }

    override suspend fun withdraw(): Result<Unit> =
        apiCall("탈퇴하지 못했습니다.") {
            accessTokenManager.withAccessToken { accessToken -> userApi.withdraw(accessToken) }
            accessTokenManager.discardLogin { }
        }
}