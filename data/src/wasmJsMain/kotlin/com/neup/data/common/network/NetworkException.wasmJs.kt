package com.neup.data.common.network

import io.ktor.client.engine.js.JsError
import kotlinx.io.IOException

internal actual fun Throwable.toNetworkExceptionOrNull(): IOException? =
    if (this is JsError || cause is JsError) IOException(message, this) else null