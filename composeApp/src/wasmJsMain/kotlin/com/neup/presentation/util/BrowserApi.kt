package com.neup.presentation.util

import kotlinx.coroutines.await
import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsBoolean
import kotlin.js.Promise

private const val BEHIND_CANVAS_Z_INDEX = "-1"
private const val IN_FRONT_OF_CANVAS_Z_INDEX = ""

internal fun HTMLElement.placeBehindCanvas() {
    setContainerZIndex(BEHIND_CANVAS_Z_INDEX)
}

internal fun HTMLElement.placeInFrontOfCanvas() {
    setContainerZIndex(IN_FRONT_OF_CANVAS_Z_INDEX)
}

@OptIn(ExperimentalWasmJsInterop::class)
internal suspend fun copyToClipboard(text: String): Boolean =
    writeClipboardText(text).await<JsBoolean>().toBoolean()

private fun HTMLElement.setContainerZIndex(zIndex: String) {
    (parentElement as? HTMLElement)?.style?.zIndex = zIndex
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun writeClipboardText(text: String): Promise<JsBoolean> = js(
    """navigator.clipboard
        ? navigator.clipboard.writeText(text).then(() => true, () => false)
        : Promise.resolve(false)"""
)