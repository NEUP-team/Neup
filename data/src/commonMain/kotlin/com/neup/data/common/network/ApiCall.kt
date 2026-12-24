package com.neup.data.common.network

import com.neup.data.common.model.ErrorResponse
import com.neup.domain.common.exception.ApiErrorException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

internal suspend fun <T> apiCall(
    fallbackMessage: String,
    request: suspend () -> T
): Result<T> = try {
    Result.success(request())
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    Result.failure(e.toApiErrorException(fallbackMessage))
} catch (e: Exception) {
    Result.failure(e)
} catch (e: Throwable) {
    Result.failure(e.toNetworkExceptionOrNull() ?: throw e)
}

private suspend fun ResponseException.toApiErrorException(
    fallbackMessage: String
): ApiErrorException {
    val body = response.bodyAsText()
    val error = try {
        NeupJson.decodeFromString<ErrorResponse>(body)
    } catch (_: SerializationException) {
        null
    }

    return ApiErrorException(message = error?.message ?: fallbackMessage, code = error?.code)
}