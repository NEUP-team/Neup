package com.neup.data.feature.auth.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.auth.model.AccessTokenResponse
import io.ktor.client.call.body
import io.ktor.client.request.post

class AuthApi(private val httpClient: NeupHttpClient) {
    internal suspend fun refreshToken(): AccessTokenResponse =
        httpClient.client.post("/api/v1/auth/refresh").body()

    internal suspend fun logout() {
        httpClient.client.post("/api/v1/auth/logout")
    }
}