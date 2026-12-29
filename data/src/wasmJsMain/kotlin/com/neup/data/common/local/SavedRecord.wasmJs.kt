package com.neup.data.common.local

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun getSavedRecord(key: String): String? = getLocalStorageRecord(key)

internal actual fun saveRecord(key: String, value: String) = saveLocalStorageRecord(key, value)

internal actual fun clearSavedRecord(key: String) = clearLocalStorageRecord(key)

@OptIn(ExperimentalWasmJsInterop::class)
private fun getLocalStorageRecord(key: String): String? = js(
    """{
        try {
            return localStorage.getItem(key);
        } catch (e) {
            return null;
        }
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun saveLocalStorageRecord(key: String, value: String): Unit = js(
    """{
        try { localStorage.setItem(key, value); } catch (e) { }
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun clearLocalStorageRecord(key: String): Unit = js(
    """{
        try { localStorage.removeItem(key); } catch (e) { }
    }"""
)