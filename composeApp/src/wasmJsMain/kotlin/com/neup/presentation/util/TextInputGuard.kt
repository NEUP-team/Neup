package com.neup.presentation.util

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.Node
import org.w3c.dom.events.Event
import kotlin.js.ExperimentalWasmJsInterop

private const val BACKING_FIELD_CLASS = "compose-backing-field"
private const val FRAMES_UNTIL_RESTORE = 2
internal const val BEFORE_INPUT_EVENT = "beforeinput"
internal const val COMPOSITION_END_EVENT = "compositionend"

// Compose 1.13.0이 처리하지 않은 입력을 늦은 글자로 덮어써, 처리할 때까지 미룬다
internal fun installTextInputGuard() {
    val guard = TextInputGuard { onFrame -> window.requestAnimationFrame { onFrame() } }

    document.addEventListener(BEFORE_INPUT_EVENT, { event ->
        if (event.backingField() != null) fillReplacementText(event)
    }, true)
    document.addEventListener(BEFORE_INPUT_EVENT, { event ->
        if (!isLineBreak(event)) event.backingField()?.let(guard::onInput)
    })
    document.addEventListener(COMPOSITION_END_EVENT, { event ->
        event.backingField()?.let(guard::onInput)
    })
    interceptSelection(guard::deferSelection)
}

internal class TextInputGuard(private val requestFrame: (() -> Unit) -> Unit) {
    private var field: HTMLElement? = null
    private var isInputPending = false
    private var inputCount = 0
    private var deferredText: String? = null
    private var deferredSelection: IntRange? = null

    fun onInput(inputField: HTMLElement) {
        if (inputField !== field) attach(inputField)

        inputCount++
        deferredText = null
        deferredSelection = null
        if (isInputPending) return

        isInputPending = true
        requestFrame {
            isInputPending = false
            restoreAfterFrames(remainingFrames = FRAMES_UNTIL_RESTORE, lastInputCount = inputCount)
        }
    }

    fun deferSelection(node: Node, start: Int, end: Int): Boolean {
        if (node !== field && node.parentNode !== field) return false

        deferredSelection = if (isInputPending) start..end else null
        return isInputPending
    }

    private fun attach(inputField: HTMLElement) {
        field = inputField
        interceptTextContent(inputField) { text -> inputField === field && deferText(text) }
    }

    private fun deferText(text: String): Boolean {
        deferredText = if (isInputPending) text else null
        return isInputPending
    }

    private fun restoreAfterFrames(remainingFrames: Int, lastInputCount: Int) {
        if (inputCount != lastInputCount) return
        if (remainingFrames == 0) {
            restoreDeferred()
            return
        }

        val nextRemainingFrames = remainingFrames - 1
        requestFrame {
            restoreAfterFrames(
                remainingFrames = nextRemainingFrames,
                lastInputCount = lastInputCount
            )
        }
    }

    private fun restoreDeferred() {
        val currentField = field ?: return
        val text = deferredText
        val selection = deferredSelection
        deferredText = null
        deferredSelection = null
        if (!currentField.isConnected) return

        if (text != null) currentField.textContent = text
        if (selection != null) currentField.select(selection)
    }
}

private fun HTMLElement.select(selection: IntRange) {
    val node = firstChild ?: return
    val textLength = textContent.orEmpty().length

    setSelection(
        node = node,
        start = selection.first.coerceAtMost(textLength),
        end = selection.last.coerceAtMost(textLength)
    )
}

@OptIn(ExperimentalWasmJsInterop::class)
internal fun Event.backingField(): HTMLElement? {
    val origin = composedPath()[0] as? HTMLElement
    return origin?.takeIf { element -> element.classList.contains(BACKING_FIELD_CLASS) }
}

@OptIn(ExperimentalWasmJsInterop::class)
internal fun isLineBreak(event: Event): Boolean =
    js("event.inputType === 'insertParagraph' || event.inputType === 'insertLineBreak'")

// Compose 1.13.0은 Safari가 dataTransfer에 담아 보낸 글자를 읽지 않는다. 1.14.0부터는 필요 없다
@OptIn(ExperimentalWasmJsInterop::class)
internal fun fillReplacementText(event: Event): Unit = js(
    """{
        if (event.inputType !== "insertReplacementText" || event.data !== null) return;

        const text = event.dataTransfer?.getData("text/plain");
        if (text) Object.defineProperty(event, "data", { value: text });
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun interceptTextContent(field: HTMLElement, shouldDefer: (String) -> Boolean): Unit = js(
    """{
        const native = Object.getOwnPropertyDescriptor(Node.prototype, "textContent");
        Object.defineProperty(field, "textContent", {
            configurable: true,
            get() { return native.get.call(this); },
            set(text) {
                if (shouldDefer(text)) return;

                const current = native.get.call(this);
                const hasLastEmptyLine = this.tagName === "DIV" && current === text + "\n";
                if (current !== text && !hasLastEmptyLine) native.set.call(this, text);
            }
        });
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
internal fun interceptSelection(shouldDefer: (Node, Int, Int) -> Boolean): Unit = js(
    """{
        const native = Selection.prototype.setBaseAndExtent;
        const isSame = (selection, startNode, start, endNode, end) => {
            const root = startNode.getRootNode();
            if (!(root instanceof ShadowRoot) || !selection.getComposedRanges) return false;

            const current = selection.getComposedRanges({ shadowRoots: [root] })[0];
            return current?.startContainer === startNode && current.startOffset === start &&
                current.endContainer === endNode && current.endOffset === end;
        };
        Selection.prototype.setBaseAndExtent = function (startNode, start, endNode, end) {
            if (shouldDefer(startNode, start, end)) return;
            if (isSame(this, startNode, start, endNode, end)) return;

            native.call(this, startNode, start, endNode, end);
        };
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun setSelection(node: Node, start: Int, end: Int): Unit =
    js("window.getSelection().setBaseAndExtent(node, start, node, end)")