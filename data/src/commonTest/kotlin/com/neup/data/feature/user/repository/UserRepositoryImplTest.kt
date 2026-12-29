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
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.auth.usecase.RestoreLoginUseCase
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
import kotlin.test.assertTrue

private const val REFRESH_PATH = "/api/v1/auth/refresh"

class UserRepositoryImplTest {
    private var refreshStatus = HttpStatusCode.OK
    private var responseStatus = HttpStatusCode.OK
    private var expiredCount = 0
    private val requests = mutableListOf<String>()
    private val bodies = mutableListOf<String>()
    private var responseContent = """{"id":1,"isNicknameConfirmed":false}"""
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
        assertEquals(Result.success(user), createRepositories().user.getMyInfo())
    }

    @Test
    fun `닉네임을 다시 바꿀 수 있는 때를 읽고 null이면 없는 것으로 본다`() = runTest {
        val changeableAt = "2027-01-28T08:00:00Z"
        responseContent = """{"id":1,"isNicknameConfirmed":false,"nicknameChangeableAt":null}"""
        val unlimitedResult = createRepositories().user.getMyInfo()
        responseContent =
            """{"id":1,"isNicknameConfirmed":false,"nicknameChangeableAt":"$changeableAt"}"""
        val limitedResult = createRepositories().user.getMyInfo()

        assertEquals(Result.success(user), unlimitedResult)
        assertEquals(
            Result.success(user.copy(nicknameChangeableAt = changeableAt)),
            limitedResult
        )
    }

    @Test
    fun `닉네임을 고치면 새 닉네임만 보낸다`() = runTest {
        createRepositories().user.updateMyInfo(UserUpdateBoard(nickname = "모카"))

        assertEquals(listOf("PATCH /api/v1/users/me"), requests)
        assertEquals("""{"nickname":"모카"}""", bodies.single())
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
    fun `로그인한 적이 있으면 내 정보를 불러와 로그인 상태로 시작한다`() = runTest {
        saveLoginRecord()

        assertEquals(Result.success(user), createRepositories().restoreLogin())
    }

    @Test
    fun `다시 열었을 때 로그인이 만료됐으면 실패로 돌려주고 기록을 지운다`() = runTest {
        saveLoginRecord()
        refreshStatus = HttpStatusCode.Unauthorized

        assertTrue(createRepositories().restoreLogin().isFailure)
        assertFalse(hasSavedLoginRecord())
        assertEquals(1, expiredCount)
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
                respondJson(
                    content = responseContent,
                    status = responseStatus
                )
            }
        }
        val authApi = AuthApi(httpClient)
        val accessTokenManager = AccessTokenManager(
            authApi = authApi,
            onLoginExpired = { expiredCount++ }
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
        suspend fun restoreLogin(): Result<UserBoard?> =
            RestoreLoginUseCase(authRepository = auth, userRepository = user)()
    }
}