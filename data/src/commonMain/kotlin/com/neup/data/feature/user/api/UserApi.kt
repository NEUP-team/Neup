package com.neup.data.feature.user.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.user.model.UserResponse
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get

class UserApi(private val httpClient: NeupHttpClient) {
    internal suspend fun getMyInfo(accessToken: String): UserResponse =
        httpClient.client.get("/api/v1/users/me") {
            bearerAuth(accessToken)
        }.body()
}