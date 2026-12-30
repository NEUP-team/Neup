package com.neup.data.feature.auth.repository

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.respondJson
import com.neup.data.common.network.testHttpClient
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.user.api.UserApi
import com.neup.data.feature.user.repository.UserRepositoryImpl
import com.neup.domain.common.exception.ApiErrorException
import com.neup.domain.feature.auth.model.SignupBoard
import com.neup.domain.feature.auth.usecase.SignUpUseCase
import com.neup.domain.feature.user.model.ConsentUpdateBoard
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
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

private const val SIGNUP_PATH = "/api/v1/auth/signup"
private const val USER_PATH = "/api/v1/users/me"
private const val CONSENT_PATH = "/api/v1/users/me/consent"

class AuthRepositoryImplTest {
    private var signupStatus = HttpStatusCode.Created
    private var signupContent = """{"accessToken":"signup-token","expiresAt":""}"""
    private var userStatus = HttpStatusCode.OK
    private val requests = mutableListOf<String>()
    private val bodies = mutableListOf<String>()
    private val authorizations = mutableSetOf<String?>()
    private val consent = ConsentUpdateBoard(
        termsVersion = 1,
        isOver14 = true,
        isTermsAgreed = true,
        isAnalyticsAgreed = false
    )

    @BeforeTest
    fun setUp() = clearLoginRecord()

    @AfterTest
    fun tearDown() = clearLoginRecord()

    @Test
    fun `가입하지 않은 사람이 동의할 약관 판을 읽는다`() = runTest {
        signupStatus = HttpStatusCode.OK
        signupContent = """{"termsVersion":3}"""

        val result = createRepositories().auth.getSignup()

        assertEquals(Result.success(SignupBoard(termsVersion = 3)), result)
        assertEquals(listOf("GET $SIGNUP_PATH"), requests)
        assertFalse(hasSavedLoginRecord())
    }

    @Test
    fun `가입하면 고른 것을 보내고 받은 토큰으로 바로 내 정보를 불러온다`() = runTest {
        val loginUser = createRepositories().signUp(consent).getOrThrow()

        assertEquals(1L, loginUser.user.id)
        assertFalse(loginUser.consent.isRequired)
        assertEquals("POST $SIGNUP_PATH", requests.first())
        assertEquals(setOf("GET $USER_PATH", "GET $CONSENT_PATH"), requests.drop(1).toSet())
        assertEquals(setOf<String?>("Bearer signup-token"), authorizations)
        assertEquals(
            """{"termsVersion":1,"isOver14":true,"isTermsAgreed":true,"isAnalyticsAgreed":false}""",
            bodies.first()
        )
        assertTrue(hasSavedLoginRecord())
    }

    @Test
    fun `가입할 시간이 지났으면 오류 코드를 올리고 로그인하지 않은 채로 둔다`() = runTest {
        signupStatus = HttpStatusCode.Unauthorized
        signupContent = """{"code":"SIGNUP_EXPIRED","message":"다시 로그인해 주세요."}"""

        val signupResult = createRepositories().auth.getSignup()
        val signUpResult = createRepositories().signUp(consent)

        assertEquals("SIGNUP_EXPIRED", signupResult.errorCode())
        assertEquals("SIGNUP_EXPIRED", signUpResult.errorCode())
        assertEquals(listOf("GET $SIGNUP_PATH", "POST $SIGNUP_PATH"), requests)
        assertFalse(hasSavedLoginRecord())
    }

    @Test
    fun `약관이 바뀌어 가입하지 못해도 다시 보내면 가입한다`() = runTest {
        val repositories = createRepositories()
        val succeededContent = signupContent
        signupStatus = HttpStatusCode.Conflict
        signupContent = """{"code":"TERMS_VERSION_MISMATCH","message":"약관이 바뀌었습니다."}"""
        val failedResult = repositories.signUp(consent)
        signupStatus = HttpStatusCode.Created
        signupContent = succeededContent

        val succeededResult = repositories.signUp(consent.copy(termsVersion = 2))

        assertEquals("TERMS_VERSION_MISMATCH", failedResult.errorCode())
        assertTrue(succeededResult.isSuccess)
    }

    @Test
    fun `가입한 뒤 내 정보를 받지 못하면 실패로 돌려주고 로그인은 유지한다`() = runTest {
        userStatus = HttpStatusCode.InternalServerError

        val result = createRepositories().signUp(consent)

        assertTrue(result.isFailure)
        assertTrue(hasSavedLoginRecord())
    }

    private fun Result<*>.errorCode(): String? =
        assertIs<ApiErrorException>(exceptionOrNull()).code

    private fun TestScope.createRepositories(): Repositories {
        val httpClient = testHttpClient { request ->
            val path = request.url.encodedPath
            requests += "${request.method.value} $path"
            bodies += request.body.toByteArray().decodeToString()
            if (path != SIGNUP_PATH) authorizations += request.headers[HttpHeaders.Authorization]
            when (path) {
                SIGNUP_PATH -> respondJson(content = signupContent, status = signupStatus)

                CONSENT_PATH -> {
                    respondJson(
                        content = """{"termsVersion":1,"isRequired":false,"isAnalyticsAgreed":false}""",
                        status = HttpStatusCode.OK
                    )
                }

                else -> {
                    respondJson(
                        content = """{"id":1,"isNicknameConfirmed":false}""",
                        status = userStatus
                    )
                }
            }
        }
        val authApi = AuthApi(httpClient)
        val accessTokenManager = AccessTokenManager(
            authApi = authApi,
            onLoginExpired = {},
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
        user: UserRepositoryImpl
    ) {
        val signUp = SignUpUseCase(authRepository = auth, userRepository = user)
    }
}