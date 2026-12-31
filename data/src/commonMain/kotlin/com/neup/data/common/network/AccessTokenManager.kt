package com.neup.data.common.network

import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.auth.local.saveLoginRecord
import com.neup.data.feature.auth.model.AccessTokenResponse
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val CONSENT_REQUIRED = "CONSENT_REQUIRED"
private const val ACCOUNT_SUSPENDED = "ACCOUNT_SUSPENDED"

class AccessTokenManager(
    private val authApi: AuthApi,
    private val onLoginExpired: () -> Unit,
    private val onConsentRequired: () -> Unit,
    private val onAccountSuspended: () -> Unit
) {
    private val refreshMutex = Mutex()
    private var accessToken: String? = null

    internal suspend fun <T> withAccessToken(request: suspend (String) -> T): T =
        try {
            requestWithRefresh(request)
        } catch (e: ResponseException) {
            when (e.forbiddenCode()) {
                CONSENT_REQUIRED -> onConsentRequired()
                ACCOUNT_SUSPENDED -> endSuspendedLogin()
            }
            throw e
        }

    internal suspend fun <T> withAccessTokenIfLoggedIn(request: suspend (String?) -> T): T {
        if (accessToken == null && !hasSavedLoginRecord()) return request(null)

        return try {
            withAccessToken(request)
        } catch (e: ResponseException) {
            if (!e.isUnauthorized) throw e
            request(null)
        }
    }

    internal suspend fun startLogin(requestLogin: suspend () -> AccessTokenResponse) {
        withContext(NonCancellable) {
            refreshMutex.withLock {
                withRefreshLock { saveLogin(requestLogin()) }
            }
        }
    }

    internal suspend fun discardLogin(requestLogout: suspend () -> Unit) {
        withContext(NonCancellable) {
            refreshMutex.withLock {
                withRefreshLock {
                    requestLogout()
                    accessToken = null
                    clearLoginRecord()
                }
            }
        }
    }

    private suspend fun <T> requestWithRefresh(request: suspend (String) -> T): T {
        val token = accessToken ?: refreshAccessToken(rejectedToken = null)

        return try {
            request(token)
        } catch (e: ResponseException) {
            if (!e.isUnauthorized) throw e
            request(refreshAccessToken(rejectedToken = token))
        }
    }

    private suspend fun refreshAccessToken(rejectedToken: String?): String =
        withContext(NonCancellable) {
            refreshMutex.withLock {
                accessToken?.takeIf { token -> token != rejectedToken }
                    ?: withRefreshLock { requestAccessToken() }
            }
        }

    private suspend fun requestAccessToken(): String {
        accessToken = null

        val response = try {
            authApi.refreshToken()
        } catch (e: ResponseException) {
            if (e.isUnauthorized) {
                clearLoginRecord()
                onLoginExpired()
            }
            throw e
        }
        saveLogin(response)

        return response.accessToken
    }

    private fun endSuspendedLogin() {
        accessToken = null
        clearLoginRecord()
        onAccountSuspended()
    }

    private fun saveLogin(response: AccessTokenResponse) {
        accessToken = response.accessToken
        saveLoginRecord()
    }
}

private val ResponseException.isUnauthorized: Boolean
    get() = response.status == HttpStatusCode.Unauthorized

private suspend fun ResponseException.forbiddenCode(): String? =
    if (response.status == HttpStatusCode.Forbidden) toErrorResponseOrNull()?.code else null