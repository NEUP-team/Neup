package com.neup.data.common.network

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlinx.coroutines.await

@OptIn(ExperimentalWasmJsInterop::class)
internal actual suspend fun <T> withRefreshLock(block: suspend () -> T): T {
    val releaseLock = requestBrowserLock().await<JsAny>()

    return try {
        block()
    } finally {
        releaseBrowserLock(releaseLock)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun requestBrowserLock(): Promise<JsAny> = js(
    """{
        if (!navigator.locks) return Promise.resolve(() => {});
        return new Promise((resolve, reject) => {
            navigator.locks
                .request("neup.refreshToken", () => new Promise((release) => resolve(release)))
                .catch(reject);
        });
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun releaseBrowserLock(releaseLock: JsAny): Unit = js("releaseLock()")