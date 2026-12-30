package com.neup.data.feature.auth.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.auth.model.AccessTokenResponse
import com.neup.data.feature.auth.model.SignupResponse
import com.neup.data.feature.user.model.ConsentUpdateRequest
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApi(private val httpClient: NeupHttpClient) {
    internal suspend fun getSignup(): SignupResponse =
        httpClient.client.get("/api/v1/auth/signup").body()

    internal suspend fun signUp(request: ConsentUpdateRequest): AccessTokenResponse =
        httpClient.client.post("/api/v1/auth/signup") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun refreshToken(): AccessTokenResponse =
        httpClient.client.post("/api/v1/auth/refresh").body()

    internal suspend fun logout() {
        httpClient.client.post("/api/v1/auth/logout")
    }
}