package com.neup.data.common.network

import com.neup.domain.common.exception.ApiErrorException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

private const val FALLBACK_MESSAGE = "불러오지 못했습니다."

class ApiCallTest {
    @Test
    fun `서버가 보낸 오류 코드와 문구를 그대로 올린다`() = runTest {
        val error = requestError(
            content = """{"code":"POST_NOT_FOUND","message":"없는 글입니다."}""",
            status = HttpStatusCode.NotFound
        )

        assertEquals("POST_NOT_FOUND", error.code)
        assertEquals("없는 글입니다.", error.message)
    }

    @Test
    fun `읽을 수 없는 오류 응답은 내용을 보여 주지 않고 정해 둔 문구를 쓴다`() = runTest {
        val error = requestError(
            content = "<html>502 Bad Gateway</html>",
            status = HttpStatusCode.BadGateway
        )

        assertNull(error.code)
        assertEquals(FALLBACK_MESSAGE, error.message)
    }

    @Test
    fun `네트워크 오류는 실패로 돌려준다`() = runTest {
        val result = apiCall<Unit>(FALLBACK_MESSAGE) { throw IOException("끊김") }

        assertIs<IOException>(result.exceptionOrNull())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `응답이 오지 않으면 40초 뒤 네트워크 오류로 끝낸다`() = runTest {
        val httpClient = testHttpClient { awaitCancellation() }

        val result = apiCall(FALLBACK_MESSAGE) { httpClient.client.get("/api/v1/test") }

        assertIs<IOException>(result.exceptionOrNull())
        assertEquals(40_000L, currentTime)
    }

    @Test
    fun `취소는 실패로 바꾸지 않고 그대로 던진다`() = runTest {
        assertFailsWith<CancellationException> {
            apiCall<Unit>(FALLBACK_MESSAGE) { throw CancellationException("화면을 떠남") }
        }
    }

    private suspend fun TestScope.requestError(
        content: String,
        status: HttpStatusCode
    ): ApiErrorException {
        val httpClient = testHttpClient { respondJson(content = content, status = status) }
        val result = apiCall(FALLBACK_MESSAGE) { httpClient.client.get("/api/v1/test") }

        return assertIs<ApiErrorException>(result.exceptionOrNull())
    }
}