package com.neup.domain.common.exception

class ApiErrorException(
    message: String,
    val code: String?
) : Exception(message)