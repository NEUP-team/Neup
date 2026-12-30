package com.neup.presentation.util

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import kotlin.js.ExperimentalWasmJsInterop

private const val MULTI_LINE_TAG = "DIV"
private const val KEY_DOWN_EVENT = "keydown"
private const val ENTER_KEY = "Enter"

// 브라우저는 마지막 빈 줄에 커서를 두지 못하고, Compose 1.13.0은 조합을 끝내며 누른 Enter를 버린다
internal fun installEnterGuard() {
    val guard = EnterGuard { onFrame -> window.requestAnimationFrame { onFrame() } }

    showLastEmptyLine()
    document.addEventListener(KEY_DOWN_EVENT, { event ->
        event.backingField()?.let { field -> guard.onKeyDown(event as KeyboardEvent, field) }
    }, true)
    document.addEventListener(COMPOSITION_END_EVENT, { event ->
        if (event.backingField() != null) guard.onCompositionEnd()
    }, true)
    document.addEventListener(BEFORE_INPUT_EVENT, { event ->
        event.backingField()?.let(guard::attach)
    }, true)
}

internal class EnterGuard(private val requestFrame: (() -> Unit) -> Unit) {
    private var attachedField: HTMLElement? = null
    private var isCompositionJustEnded = false
    private val onBeforeInput: (Event) -> Unit = { event ->
        val field = attachedField
        if (field != null && isLineBreak(event)) onLineBreak(event, field)
    }

    fun onKeyDown(event: KeyboardEvent, field: HTMLElement) {
        val hasModifier = event.ctrlKey || event.metaKey || event.altKey
        if (event.key != ENTER_KEY || hasModifier || !field.isMultiLine()) return

        event.stopPropagation()
    }

    fun onCompositionEnd() {
        isCompositionJustEnded = true
        requestFrame { isCompositionJustEnded = false }
    }

    fun attach(field: HTMLElement) {
        if (field === attachedField) return

        attachedField?.removeEventListener(BEFORE_INPUT_EVENT, onBeforeInput, true)
        attachedField = field
        field.addEventListener(BEFORE_INPUT_EVENT, onBeforeInput, true)
    }

    private fun onLineBreak(event: Event, field: HTMLElement) {
        if (field.isMultiLine()) {
            event.preventDefault()
            event.stopImmediatePropagation()
            insertLineBreak(event, field)
        } else if (isCompositionJustEnded) {
            requestFrame { requestFrame { pressEnter(field) } }
        }
    }
}

private fun HTMLElement.isMultiLine(): Boolean = tagName == MULTI_LINE_TAG

@OptIn(ExperimentalWasmJsInterop::class)
internal fun showLastEmptyLine(): Unit = js(
    """{
        const native = Object.getOwnPropertyDescriptor(Node.prototype, "textContent");
        Object.defineProperty(Node.prototype, "textContent", {
            configurable: true,
            enumerable: true,
            get() { return native.get.call(this); },
            set(text) {
                const isField = this.tagName === "DIV" &&
                    this.classList.contains("compose-backing-field");
                native.set.call(this, isField && text?.endsWith("\n") ? text + "\n" : text);
            }
        });
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun insertLineBreak(event: Event, field: HTMLElement): Unit = js(
    """{
        const range = event.getTargetRanges()[0];
        const offsetOf = (container, offset) => {
            const before = document.createRange();
            before.setStart(field, 0);
            before.setEnd(container, offset);
            return before.toString().length;
        };
        const start = offsetOf(range.startContainer, range.startOffset);
        const end = offsetOf(range.endContainer, range.endOffset);
        const input = new InputEvent("beforeinput", {
            inputType: "insertText",
            data: "\n",
            bubbles: true,
            composed: true
        });
        Object.defineProperty(input, "getTargetRanges", {
            value: () => [{ startOffset: start, endOffset: end }]
        });
        field.dispatchEvent(input);

        const node = field.firstChild ?? field.appendChild(document.createTextNode(""));
        const caret = start + 1;
        node.replaceData(start, end - start, "\n");
        if (node.length === caret) node.appendData("\n");
        window.getSelection().collapse(node, caret);
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun pressEnter(field: HTMLElement): Unit = js(
    """{
        const enter = new KeyboardEvent("keydown", {
            key: "Enter",
            code: "Enter",
            bubbles: true,
            composed: true,
            cancelable: true
        });
        Object.defineProperty(enter, "keyCode", { value: 13 });
        field.dispatchEvent(enter);
    }"""
)