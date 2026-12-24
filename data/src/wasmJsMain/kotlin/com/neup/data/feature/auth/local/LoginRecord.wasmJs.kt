package com.neup.data.feature.auth.local

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun hasSavedLoginRecord(): Boolean = hasLocalStorageRecord()

internal actual fun saveLoginRecord() = saveLocalStorageRecord()

internal actual fun clearLoginRecord() = clearLocalStorageRecord()

@OptIn(ExperimentalWasmJsInterop::class)
private fun hasLocalStorageRecord(): Boolean = js(
    """{
        try {
            return localStorage.getItem("neup.hasLoggedIn") !== null;
        } catch (e) {
            return false;
        }
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun saveLocalStorageRecord(): Unit = js(
    """{
        try { localStorage.setItem("neup.hasLoggedIn", "true"); } catch (e) { }
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun clearLocalStorageRecord(): Unit = js(
    """{
        try { localStorage.removeItem("neup.hasLoggedIn"); } catch (e) { }
    }"""
)