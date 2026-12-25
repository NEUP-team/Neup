package com.neup.domain.common.exception

internal fun <T> Result<T>.recoverApiError(code: String, value: T): Result<T> =
    recoverCatching { exception ->
        if ((exception as? ApiErrorException)?.code == code) value else throw exception
    }