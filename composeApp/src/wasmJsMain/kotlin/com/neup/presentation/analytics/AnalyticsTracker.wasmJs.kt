package com.neup.presentation.analytics

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.toJsBoolean
import kotlin.js.toJsNumber
import kotlin.js.toJsString

@OptIn(ExperimentalWasmJsInterop::class)
actual fun trackEvent(event: AnalyticsEvent) {
    val eventProperties = createJsObject()
    event.properties.forEach { (key, value) ->
        setProperty(
            target = eventProperties,
            key = key,
            value = value.toJsValue()
        )
    }
    track(event.name, eventProperties)
}

actual fun identifyUser(userId: Long) {
    identify(userId.toString())
}

actual fun resetUser() {
    reset()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun Any.toJsValue(): JsAny = when (this) {
    is Boolean -> toJsBoolean()
    is Int -> toJsNumber()
    is Long -> toDouble().toJsNumber()
    else -> toString().toJsString()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun createJsObject(): JsAny = js("({})")

@OptIn(ExperimentalWasmJsInterop::class)
private fun setProperty(target: JsAny, key: String, value: JsAny) {
    js("target[key] = value")
}