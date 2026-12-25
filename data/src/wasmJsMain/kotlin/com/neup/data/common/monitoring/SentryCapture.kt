@file:JsModule("sentry-capture")

package com.neup.data.common.monitoring

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsModule

@OptIn(ExperimentalWasmJsInterop::class)
internal external fun captureException(exception: JsAny, hint: JsAny): String