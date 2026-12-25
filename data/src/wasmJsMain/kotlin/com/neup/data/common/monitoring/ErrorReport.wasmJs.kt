package com.neup.data.common.monitoring

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

internal actual fun reportError(exception: Throwable, requestName: String) {
    val error = createJsError(
        type = exception::class.simpleName ?: "Throwable",
        message = exception.message ?: "",
        stack = exception.stackTraceToString()
    )
    captureException(error, createRequestTag(requestName))
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun createJsError(type: String, message: String, stack: String): JsAny = js(
    """{
        const error = new Error(message);
        error.name = type;
        error.stack = stack;
        return error;
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun createRequestTag(requestName: String): JsAny =
    js("({ tags: { request: requestName } })")