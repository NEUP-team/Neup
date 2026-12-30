package com.neup.presentation.util

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import kotlin.js.ExperimentalWasmJsInterop

private const val UNKNOWN_KEY = "Unidentified"
private const val H_KEY_CODE = "KeyH"
private val deleteToLineStart = KeyPress(
    key = UNKNOWN_KEY,
    code = "Backspace",
    keyCode = 8,
    hasMeta = true
)
private val deleteToLineEnd = KeyPress(
    key = UNKNOWN_KEY,
    code = "KeyK",
    keyCode = 75,
    hasCtrl = true
)

// Compose 1.13.0은 브라우저의 줄 지우기를 무시하고, 맥의 Control+H는 두 번 지운다
internal fun installDeleteKeyGuard() {
    val guard = DeleteKeyGuard { onFrame -> window.requestAnimationFrame { onFrame() } }

    document.addEventListener(KEY_DOWN_EVENT, { event ->
        if (event.backingField() != null) guard.onKeyDown(event as KeyboardEvent)
    }, true)
    document.addEventListener(BEFORE_INPUT_EVENT, { event ->
        event.backingField()?.let { field -> guard.onBeforeInput(event, field) }
    }, true)
}

internal class DeleteKeyGuard(private val requestFrame: (() -> Unit) -> Unit) {
    fun onKeyDown(event: KeyboardEvent) {
        val isOnlyCtrl = event.ctrlKey && !event.metaKey && !event.altKey
        if (isOnlyCtrl && event.code == H_KEY_CODE) event.stopPropagation()
    }

    fun onBeforeInput(event: Event, field: HTMLElement) {
        val keyPress = lineDeletePress(inputType(event)) ?: return

        event.preventDefault()
        event.stopImmediatePropagation()
        requestFrame { requestFrame { field.press(keyPress) } }
    }
}

private fun lineDeletePress(inputType: String): KeyPress? = when (inputType) {
    "deleteSoftLineBackward", "deleteHardLineBackward" -> deleteToLineStart
    "deleteSoftLineForward" -> deleteToLineEnd
    else -> null
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun inputType(event: Event): String = js("event.inputType")