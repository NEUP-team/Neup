package com.neup.presentation.util

import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop

private const val BEHIND_CANVAS_Z_INDEX = "-1"
private const val IN_FRONT_OF_CANVAS_Z_INDEX = ""

internal data class KeyPress(
    val key: String,
    val code: String,
    val keyCode: Int,
    val hasCtrl: Boolean = false,
    val hasMeta: Boolean = false
)

internal fun HTMLElement.placeBehindCanvas() {
    setContainerZIndex(BEHIND_CANVAS_Z_INDEX)
}

internal fun HTMLElement.placeInFrontOfCanvas() {
    setContainerZIndex(IN_FRONT_OF_CANVAS_Z_INDEX)
}

internal fun HTMLElement.press(keyPress: KeyPress) {
    dispatchKeyDown(
        field = this,
        key = keyPress.key,
        code = keyPress.code,
        keyCode = keyPress.keyCode,
        hasCtrl = keyPress.hasCtrl,
        hasMeta = keyPress.hasMeta
    )
}

private fun HTMLElement.setContainerZIndex(zIndex: String) {
    (parentElement as? HTMLElement)?.style?.zIndex = zIndex
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun dispatchKeyDown(
    field: HTMLElement,
    key: String,
    code: String,
    keyCode: Int,
    hasCtrl: Boolean,
    hasMeta: Boolean
): Unit = js(
    """{
        const event = new KeyboardEvent("keydown", {
            key: key,
            code: code,
            ctrlKey: hasCtrl,
            metaKey: hasMeta,
            bubbles: true,
            composed: true,
            cancelable: true
        });
        Object.defineProperty(event, "keyCode", { value: keyCode });
        field.dispatchEvent(event);
    }"""
)