package com.neup.data.common.network

import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.auth.local.saveLoginRecord
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val REFRESH_PATH = "/api/v1/auth/refresh"
private const val DATA_PATH = "/api/v1/test"

class AccessTokenManagerTest {
    private var refreshStatus = HttpStatusCode.OK
    private var dataStatus = HttpStatusCode.OK
    private var refreshCount = 0
    private var expiredCount = 0
    private var consentRequiredCount = 0
    private var accountSuspendedCount = 0
    private var dataContent = "{}"
    private val refreshStarted = CompletableDeferred<Unit>()
    private var refreshAllowed = CompletableDeferred(Unit)
    private val rejectedTokens = mutableSetOf<String>()
    private val receivedAuthorizations = mutableListOf<String?>()

    @BeforeTest
    fun setUp() = clearLoginRecord()

    @AfterTest
    fun tearDown() = clearLoginRecord()

    @Test
    fun `받은 토큰은 다음 요청에도 쓴다`() = runTest {
        val session = createSession()

        repeat(2) { session.request() }

        assertEquals(1, refreshCount)
        assertEquals(listOf<String?>("Bearer token-1", "Bearer token-1"), receivedAuthorizations)
        assertTrue(hasSavedLoginRecord())
    }

    @Test
    fun `동시에 여러 요청을 보내도 토큰은 한 번만 받는다`() = runTest {
        val session = createSession()

        List(5) { async { session.request() } }.awaitAll()

        assertEquals(1, refreshCount)
    }

    @Test
    fun `토큰이 만료되면 새로 받아 한 번 더 보낸다`() = runTest {
        val session = createSession()
        session.request()
        rejectedTokens += "Bearer token-1"

        session.request()

        assertEquals("Bearer token-2", receivedAuthorizations.last())
        assertEquals(0, expiredCount)
    }

    @Test
    fun `새 토큰도 거절되면 끝없이 다시 보내지 않는다`() = runTest {
        rejectedTokens += listOf("Bearer token-1", "Bearer token-2")

        assertFailsWith<ResponseException> { createSession().request() }

        assertEquals(2, receivedAuthorizations.size)
    }

    @Test
    fun `동시에 보낸 요청의 토큰이 함께 만료돼도 한 번만 새로 받는다`() = runTest {
        val session = createSession()
        session.request()
        rejectedTokens += "Bearer token-1"

        List(5) { async { session.request() } }.awaitAll()

        assertEquals(2, refreshCount)
    }

    @Test
    fun `토큰을 받는 중에 화면을 떠나도 받은 토큰은 다음 요청에 쓴다`() = runTest {
        refreshAllowed = CompletableDeferred()
        val session = createSession()
        val leftRequest = launch { session.request() }
        refreshStarted.await()

        leftRequest.cancel()
        refreshAllowed.complete(Unit)
        session.request()

        assertEquals(1, refreshCount)
        assertEquals(listOf<String?>("Bearer token-1"), receivedAuthorizations)
    }

    @Test
    fun `로그인과 상관없는 오류면 토큰을 새로 받지 않고 실패로 둔다`() = runTest {
        saveLoginRecord()
        dataStatus = HttpStatusCode.InternalServerError
        val session = createSession()

        assertFailsWith<ResponseException> { session.request() }
        assertFailsWith<ResponseException> { session.requestIfLoggedIn() }

        assertEquals(1, refreshCount)
        assertEquals(2, receivedAuthorizations.size)
    }

    @Test
    fun `로그인이 만료되면 기록을 지우고 알린다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.Unauthorized

        assertFailsWith<ResponseException> { createSession().request() }

        assertFalse(hasSavedLoginRecord())
        assertEquals(1, expiredCount)
    }

    @Test
    fun `서버 문제로 토큰을 받지 못하면 로그인을 유지한다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.ServiceUnavailable

        assertFailsWith<ResponseException> { createSession().request() }

        assertTrue(hasSavedLoginRecord())
        assertEquals(0, expiredCount)
    }

    @Test
    fun `토큰 응답이 오지 않으면 로그인을 유지한 채 실패한다`() = runTest {
        saveLoginRecord()
        refreshAllowed = CompletableDeferred()

        assertFailsWith<IOException> { createSession().request() }

        assertTrue(hasSavedLoginRecord())
        assertEquals(0, expiredCount)
    }

    @Test
    fun `로그인한 적이 없으면 토큰 없이 보낸다`() = runTest {
        createSession().requestIfLoggedIn()

        assertEquals(0, refreshCount)
        assertEquals(listOf<String?>(null), receivedAuthorizations)
    }

    @Test
    fun `로그인이 만료돼도 누구나 보는 요청은 토큰 없이 보낸다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.Unauthorized

        createSession().requestIfLoggedIn()

        assertEquals(listOf<String?>(null), receivedAuthorizations)
    }

    @Test
    fun `약관 동의가 필요해 거절되면 알리고 로그인은 유지한다`() = runTest {
        dataStatus = HttpStatusCode.Forbidden
        dataContent = """{"code":"CONSENT_REQUIRED","message":"약관에 동의해 주세요."}"""

        assertFailsWith<ResponseException> { createSession().request() }

        assertEquals(1, consentRequiredCount)
        assertEquals(0, expiredCount)
        assertTrue(hasSavedLoginRecord())
    }

    @Test
    fun `동의나 이용 정지와 상관없이 거절되면 알리지 않는다`() = runTest {
        val session = createSession()
        dataStatus = HttpStatusCode.Forbidden
        dataContent = """{"code":"FORBIDDEN","message":"권한이 없습니다."}"""
        assertFailsWith<ResponseException> { session.request() }
        dataContent = "<html></html>"
        assertFailsWith<ResponseException> { session.request() }

        assertEquals(0, consentRequiredCount)
        assertEquals(0, accountSuspendedCount)
        assertTrue(hasSavedLoginRecord())
    }

    @Test
    fun `이용이 정지돼 거절되면 토큰과 기록을 지우고 알린다`() = runTest {
        val session = createSession()
        session.request()
        dataStatus = HttpStatusCode.Forbidden
        dataContent = """{"code":"ACCOUNT_SUSPENDED","message":"이용이 정지되었습니다."}"""

        assertFailsWith<ResponseException> { session.request() }
        assertFalse(hasSavedLoginRecord())
        dataStatus = HttpStatusCode.OK
        session.requestIfLoggedIn()

        assertEquals(1, accountSuspendedCount)
        assertEquals(0, expiredCount)
        assertEquals(null, receivedAuthorizations.last())
    }

    @Test
    fun `로그아웃하면 토큰과 기록을 지운다`() = runTest {
        val session = createSession()
        session.request()

        session.accessTokenManager.discardLogin {}
        session.requestIfLoggedIn()

        assertFalse(hasSavedLoginRecord())
        assertEquals(null, receivedAuthorizations.last())
    }

    private fun TestScope.createSession(): Session {
        val httpClient = testHttpClient { request ->
            when (request.url.encodedPath) {
                REFRESH_PATH -> {
                    refreshCount++
                    val accessToken = "token-$refreshCount"
                    refreshStarted.complete(Unit)
                    refreshAllowed.await()
                    respondJson(
                        content = """{"accessToken":"$accessToken","expiresAt":""}""",
                        status = refreshStatus
                    )
                }

                else -> {
                    val authorization = request.headers[HttpHeaders.Authorization]
                    receivedAuthorizations += authorization
                    val isRejected = authorization in rejectedTokens
                    respondJson(
                        content = dataContent,
                        status = if (isRejected) HttpStatusCode.Unauthorized else dataStatus
                    )
                }
            }
        }
        val accessTokenManager = AccessTokenManager(
            authApi = AuthApi(httpClient),
            onLoginExpired = { expiredCount++ },
            onConsentRequired = { consentRequiredCount++ },
            onAccountSuspended = { accountSuspendedCount++ }
        )

        return Session(httpClient, accessTokenManager)
    }

    private class Session(
        private val httpClient: NeupHttpClient,
        val accessTokenManager: AccessTokenManager
    ) {
        suspend fun request(): String =
            accessTokenManager.withAccessToken { accessToken -> getData(accessToken) }

        suspend fun requestIfLoggedIn(): String =
            accessTokenManager.withAccessTokenIfLoggedIn { accessToken -> getData(accessToken) }

        private suspend fun getData(accessToken: String?): String =
            httpClient.client.get(DATA_PATH) {
                accessToken?.let { bearerAuth(it) }
            }.bodyAsText()
    }
}