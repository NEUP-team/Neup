package com.neup.data.common.network

import com.neup.data.common.model.ErrorResponse
import com.neup.data.common.monitoring.reportError
import com.neup.domain.common.exception.ApiErrorException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

private const val SERVER_UNAVAILABLE = "SERVER_UNAVAILABLE"

internal suspend fun <T> apiCall(
    fallbackMessage: String,
    request: suspend () -> T
): Result<T> = try {
    Result.success(request())
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    Result.failure(e.toApiErrorException(fallbackMessage))
} catch (e: IOException) {
    Result.failure(e)
} catch (e: Exception) {
    if (e.toNetworkExceptionOrNull() == null) reportError(e, fallbackMessage)
    Result.failure(e)
} catch (e: Throwable) {
    Result.failure(e.toNetworkExceptionOrNull() ?: throw e)
}

internal suspend fun ResponseException.toErrorResponseOrNull(): ErrorResponse? {
    val body = response.bodyAsText()

    return try {
        NeupJson.decodeFromString<ErrorResponse>(body)
    } catch (_: SerializationException) {
        null
    }
}

private suspend fun ResponseException.toApiErrorException(
    fallbackMessage: String
): ApiErrorException {
    val error = toErrorResponseOrNull()
    val exception = ApiErrorException(
        message = error?.message ?: fallbackMessage,
        code = error?.code
    )
    if (error == null || error.code == SERVER_UNAVAILABLE) reportError(exception, fallbackMessage)

    return exception
}