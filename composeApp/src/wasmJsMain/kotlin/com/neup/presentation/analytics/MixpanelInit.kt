@file:JsModule("mixpanel-init")

package com.neup.presentation.analytics

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsModule

@OptIn(ExperimentalWasmJsInterop::class)
internal external fun track(name: String, eventProperties: JsAny)

internal external fun identify(userId: String)

internal external fun reset()