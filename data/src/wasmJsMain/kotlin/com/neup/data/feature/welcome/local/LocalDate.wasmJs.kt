package com.neup.data.feature.welcome.local

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun getLocalDate(): String = formatLocalDate()

@OptIn(ExperimentalWasmJsInterop::class)
private fun formatLocalDate(): String = js(
    """{
        const now = new Date();
        const month = String(now.getMonth() + 1).padStart(2, "0");
        const day = String(now.getDate()).padStart(2, "0");
        return now.getFullYear() + "-" + month + "-" + day;
    }"""
)