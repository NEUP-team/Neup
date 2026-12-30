package com.neup.data.feature.user.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.respondJson
import com.neup.data.common.network.testHttpClient
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.auth.local.saveLoginRecord
import com.neup.data.feature.auth.repository.AuthRepositoryImpl
import com.neup.data.feature.user.api.UserApi
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.auth.usecase.RestoreLoginUseCase
import com.neup.domain.feature.user.model.AnalyticsConsentUpdateBoard
import com.neup.domain.feature.user.model.ConsentBoard
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import com.neup.domain.feature.user.model.LoginUserBoard
import com.neup.domain.feature.user.model.SanctionBoard
import com.neup.domain.feature.user.model.UserBoard
import com.neup.domain.feature.user.model.UserUpdateBoard
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val REFRESH_PATH = "/api/v1/auth/refresh"
private const val CONSENT_PATH = "/api/v1/users/me/consent"

class UserRepositoryImplTest {
    private var refreshStatus = HttpStatusCode.OK
    private var responseStatus = HttpStatusCode.OK
    private var expiredCount = 0
    private val requests = mutableListOf<String>()
    private val bodies = mutableListOf<String>()
    private var responseContent = """{"id":1,"isNicknameConfirmed":false}"""
    private var consentStatus = HttpStatusCode.OK
    private var consentContent =
        """{"termsVersion":1,"isRequired":true,"isAnalyticsAgreed":false}"""
    private val consent = ConsentBoard(
        termsVersion = 1,
        isRequired = true,
        termsAgreedAt = null,
        isAnalyticsAgreed = false
    )
    private val consentUpdate = ConsentUpdateBoard(
        termsVersion = 1,
        isOver14 = true,
        isTermsAgreed = true,
        isAnalyticsAgreed = false
    )
    private val user = UserBoard(
        id = 1L,
        nickname = null,
        isNicknameConfirmed = false,
        nicknameChangeableAt = null
    )

    @BeforeTest
    fun setUp() = clearLoginRecord()

    @AfterTest
    fun tearDown() = clearLoginRecord()

    @Test
    fun `닉네임이 없는 사람의 정보도 읽는다`() = runTest {
        val loginUser = createRepositories().user.getLoginUser().getOrThrow()

        assertEquals(user, loginUser.user)
    }

    @Test
    fun `닉네임을 다시 바꿀 수 있는 때를 읽고 null이면 없는 것으로 본다`() = runTest {
        val changeableAt = "2027-01-28T08:00:00Z"
        responseContent = """{"id":1,"isNicknameConfirmed":false,"nicknameChangeableAt":null}"""
        val unlimitedUser = createRepositories().user.getLoginUser().getOrThrow().user
        responseContent =
            """{"id":1,"isNicknameConfirmed":false,"nicknameChangeableAt":"$changeableAt"}"""
        val limitedUser = createRepositories().user.getLoginUser().getOrThrow().user

        assertEquals(user, unlimitedUser)
        assertEquals(user.copy(nicknameChangeableAt = changeableAt), limitedUser)
    }

    @Test
    fun `닉네임을 고치면 새 닉네임만 보낸다`() = runTest {
        createRepositories().user.updateMyInfo(UserUpdateBoard(nickname = "모카"))

        assertEquals(listOf("PATCH /api/v1/users/me"), requests)
        assertEquals("""{"nickname":"모카"}""", bodies.single())
    }

    @Test
    fun `로그인한 사람의 정보와 동의 상태를 함께 불러온다`() = runTest {
        val result = createRepositories().user.getLoginUser()

        assertEquals(Result.success(LoginUserBoard(user = user, consent = consent)), result)
        assertEquals(
            setOf("GET /api/v1/users/me", "GET $CONSENT_PATH"),
            requests.toSet()
        )
    }

    @Test
    fun `정보나 동의 상태 가운데 하나라도 받지 못하면 실패로 돌려준다`() = runTest {
        consentStatus = HttpStatusCode.InternalServerError
        val consentFailedResult = createRepositories().user.getLoginUser()
        consentStatus = HttpStatusCode.OK
        responseStatus = HttpStatusCode.InternalServerError
        val userFailedResult = createRepositories().user.getLoginUser()

        assertTrue(consentFailedResult.isFailure)
        assertTrue(userFailedResult.isFailure)
    }

    @Test
    fun `동의하면 고른 것을 보내고 바뀐 상태를 돌려준다`() = runTest {
        val agreedAt = "2026-12-30T00:00:00Z"
        consentContent = """{"termsVersion":1,"isRequired":false,"termsAgreedAt":"$agreedAt",""" +
            """"isAnalyticsAgreed":false}"""

        val result = createRepositories().user.updateMyConsent(consentUpdate)

        assertEquals(
            Result.success(consent.copy(isRequired = false, termsAgreedAt = agreedAt)),
            result
        )
        assertEquals(listOf("PUT $CONSENT_PATH"), requests)
        assertEquals(
            """{"termsVersion":1,"isOver14":true,"isTermsAgreed":true,"isAnalyticsAgreed":false}""",
            bodies.single()
        )
    }

    @Test
    fun `약관이 바뀌어 거절되면 서버의 오류 코드를 그대로 올린다`() = runTest {
        consentStatus = HttpStatusCode.Conflict
        consentContent = """{"code":"TERMS_VERSION_MISMATCH","message":"약관이 바뀌었습니다."}"""

        val result = createRepositories().user.updateMyConsent(consentUpdate)

        val error = assertIs<ApiErrorException>(result.exceptionOrNull())
        assertEquals("TERMS_VERSION_MISMATCH", error.code)
    }

    @Test
    fun `이용 기록 동의만 바꾸고 바뀐 상태를 돌려준다`() = runTest {
        consentContent = """{"termsVersion":1,"isRequired":false,"isAnalyticsAgreed":true}"""

        val update = AnalyticsConsentUpdateBoard(isAgreed = true)
        val result = createRepositories().user.updateAnalyticsConsent(update)

        assertEquals(
            Result.success(consent.copy(isRequired = false, isAnalyticsAgreed = true)),
            result
        )
        assertEquals(listOf("PUT $CONSENT_PATH/analytics"), requests)
        assertEquals("""{"isAgreed":true}""", bodies.single())
    }

    @Test
    fun `탈퇴하면 로그인 기록을 지우고 만료로 알리지 않는다`() = runTest {
        saveLoginRecord()

        val result = createRepositories().user.withdraw()

        assertTrue(result.isSuccess)
        assertFalse(hasSavedLoginRecord())
        assertEquals(0, expiredCount)
    }

    @Test
    fun `탈퇴하지 못하면 로그인을 유지한다`() = runTest {
        saveLoginRecord()
        responseStatus = HttpStatusCode.InternalServerError

        val result = createRepositories().user.withdraw()

        assertTrue(result.isFailure)
        assertTrue(hasSavedLoginRecord())
    }

    @Test
    fun `로그아웃하면 기록을 지우고 실패하면 유지한다`() = runTest {
        saveLoginRecord()
        responseStatus = HttpStatusCode.InternalServerError
        val logout = LogoutUseCase(createRepositories().auth)

        val failedResult = logout()
        val isRecordKept = hasSavedLoginRecord()
        responseStatus = HttpStatusCode.OK
        val succeededResult = logout()

        assertTrue(failedResult.isFailure)
        assertTrue(isRecordKept)
        assertTrue(succeededResult.isSuccess)
        assertFalse(hasSavedLoginRecord())
    }

    @Test
    fun `로그인한 적이 없으면 요청하지 않고 로그아웃 상태로 시작한다`() = runTest {
        assertEquals(Result.success(null), createRepositories().restoreLogin())
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `로그인한 적이 있으면 내 정보와 동의 상태를 불러와 시작한다`() = runTest {
        saveLoginRecord()

        assertEquals(
            Result.success(LoginUserBoard(user = user, consent = consent)),
            createRepositories().restoreLogin()
        )
    }

    @Test
    fun `다시 열었을 때 로그인이 만료됐으면 실패로 돌려주고 기록을 지운다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.Unauthorized

        assertTrue(createRepositories().restoreLogin().isFailure)
        assertFalse(hasSavedLoginRecord())
        assertEquals(1, expiredCount)
    }

    @Test
    fun `내 이용 제한을 읽고 null이거나 빠진 값은 없는 것으로 본다`() = runTest {
        val repository = createRepositories().user
        responseContent = """
            {
              "writeSuspendedUntil":"2027-01-05T04:00:00Z",
              "writeSuspensionReason":"CONTENT_REMOVED",
              "violatedRule":"SPAM"
            }
        """
        val sanction = repository.getMySanction().getOrThrow()
        responseContent =
            """{"writeSuspendedUntil":null,"writeSuspensionReason":null,"violatedRule":null}"""
        val emptySanction = repository.getMySanction().getOrThrow()
        responseContent =
            """{"writeSuspendedUntil":"2027-01-05T04:00:00Z","violatedRule":"SPAM"}"""
        val reasonMissingSanction = repository.getMySanction().getOrThrow()

        assertEquals("GET /api/v1/users/me/sanction", requests.first())
        assertEquals(
            SanctionBoard("2027-01-05T04:00:00Z", "CONTENT_REMOVED", "SPAM"),
            sanction
        )
        assertEquals(SanctionBoard(null, null, null), emptySanction)
        assertEquals(
            SanctionBoard("2027-01-05T04:00:00Z", null, "SPAM"),
            reasonMissingSanction
        )
    }

    @Test
    fun `이용 제한을 불러오지 못하면 서버가 준 코드를 넘긴다`() = runTest {
        responseStatus = HttpStatusCode.Forbidden
        responseContent = """{"code":"ACCOUNT_SUSPENDED","message":"이용이 정지되었습니다."}"""

        val exception = createRepositories().user.getMySanction().exceptionOrNull()

        assertEquals("ACCOUNT_SUSPENDED", assertIs<ApiErrorException>(exception).code)
    }

    private fun TestScope.createRepositories(): Repositories {
        val httpClient = testHttpClient { request ->
            if (request.url.encodedPath == REFRESH_PATH) {
                respondJson(
                    content = """{"accessToken":"token","expiresAt":""}""",
                    status = refreshStatus
                )
            } else {
                requests += "${request.method.value} ${request.url.encodedPath}"
                bodies += request.body.toByteArray().decodeToString()
                if (request.url.encodedPath.startsWith(CONSENT_PATH)) {
                    respondJson(content = consentContent, status = consentStatus)
                } else {
                    respondJson(content = responseContent, status = responseStatus)
                }
            }
        }
        val authApi = AuthApi(httpClient)
        val accessTokenManager = AccessTokenManager(
            authApi = authApi,
            onLoginExpired = { expiredCount++ },
            onConsentRequired = {},
            onAccountSuspended = {}
        )

        return Repositories(
            auth = AuthRepositoryImpl(authApi, accessTokenManager),
            user = UserRepositoryImpl(UserApi(httpClient), accessTokenManager)
        )
    }

    private class Repositories(
        val auth: AuthRepositoryImpl,
        val user: UserRepositoryImpl
    ) {
        suspend fun restoreLogin(): Result<LoginUserBoard?> =
            RestoreLoginUseCase(authRepository = auth, userRepository = user)()
    }
}