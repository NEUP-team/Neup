package com.neup.domain.common.exception

import kotlin.test.Test
import kotlin.test.assertEquals

class ApiErrorRecoveryTest {
    @Test
    fun `정해 둔 오류 코드만 값으로 바꾼다`() {
        val notFound = failureOf(ApiErrorCode.POST_NOT_FOUND)
        val forbidden = failureOf("FORBIDDEN")

        assertEquals(
            Result.success(null),
            notFound.recoverApiError(ApiErrorCode.POST_NOT_FOUND, null)
        )
        assertEquals(forbidden, forbidden.recoverApiError(ApiErrorCode.POST_NOT_FOUND, null))
    }

    @Test
    fun `서버 오류 응답이 아니면 실패로 남긴다`() {
        val failure = Result.failure<String?>(IllegalStateException("POST_NOT_FOUND"))

        assertEquals(failure, failure.recoverApiError(ApiErrorCode.POST_NOT_FOUND, null))
    }

    private fun failureOf(code: String): Result<String?> =
        Result.failure(ApiErrorException(message = "실패", code = code))
}