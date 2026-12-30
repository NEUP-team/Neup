package com.neup.data.feature.user.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.user.model.AnalyticsConsentUpdateRequest
import com.neup.data.feature.user.model.ConsentResponse
import com.neup.data.feature.user.model.ConsentUpdateRequest
import com.neup.data.feature.user.model.SanctionResponse
import com.neup.data.feature.user.model.UserResponse
import com.neup.data.feature.user.model.UserUpdateRequest
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class UserApi(private val httpClient: NeupHttpClient) {
    internal suspend fun getMyInfo(accessToken: String): UserResponse =
        httpClient.client.get("/api/v1/users/me") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun getMyConsent(accessToken: String): ConsentResponse =
        httpClient.client.get("/api/v1/users/me/consent") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun updateMyInfo(
        accessToken: String,
        request: UserUpdateRequest
    ): UserResponse =
        httpClient.client.patch("/api/v1/users/me") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun updateMyConsent(
        accessToken: String,
        request: ConsentUpdateRequest
    ): ConsentResponse =
        httpClient.client.put("/api/v1/users/me/consent") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun updateAnalyticsConsent(
        accessToken: String,
        request: AnalyticsConsentUpdateRequest
    ): ConsentResponse =
        httpClient.client.put("/api/v1/users/me/consent/analytics") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun getMySanction(accessToken: String): SanctionResponse =
        httpClient.client.get("/api/v1/users/me/sanction") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun withdraw(accessToken: String) {
        httpClient.client.delete("/api/v1/users/me") {
            bearerAuth(accessToken)
        }
    }
}