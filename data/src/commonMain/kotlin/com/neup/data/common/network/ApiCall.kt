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

private suspend fun ResponseException.toApiErrorException(
    fallbackMessage: String
): ApiErrorException {
    val body = response.bodyAsText()
    val error = try {
        NeupJson.decodeFromString<ErrorResponse>(body)
    } catch (_: SerializationException) {
        null
    }

    val exception = ApiErrorException(
        message = error?.message ?: fallbackMessage,
        code = error?.code
    )
    if (error == null || error.code == SERVER_UNAVAILABLE) reportError(exception, fallbackMessage)

    return exception
}