package com.neup.presentation.util

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.events.KeyboardEventInit
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeleteKeyGuardTest {
    private val frames = ArrayDeque<() -> Unit>()
    private val guard = DeleteKeyGuard { onFrame -> frames.addLast(onFrame) }
    private val receivedKeys = mutableListOf<String>()
    private var receivedInputCount = 0
    private lateinit var field: HTMLElement
    private val onBeforeInput: (Event) -> Unit = { event -> guard.onBeforeInput(event, field) }
    private val onKeyDown: (Event) -> Unit = { event -> guard.onKeyDown(event as KeyboardEvent) }

    @BeforeTest
    fun setUp() {
        field = document.createElement("div") as HTMLElement
        field.addEventListener("beforeinput", { receivedInputCount++ })
        field.addEventListener("keydown", { event -> receivedKeys += describeKey(event) })
        checkNotNull(document.body).appendChild(field)
        document.addEventListener("beforeinput", onBeforeInput, true)
        document.addEventListener("keydown", onKeyDown, true)
    }

    @AfterTest
    fun tearDown() {
        document.removeEventListener("beforeinput", onBeforeInput, true)
        document.removeEventListener("keydown", onKeyDown, true)
        field.remove()
    }

    @Test
    fun `커서 앞의 줄을 지우면 브라우저 대신 Compose가 지우게 한다`() {
        val event = delete("deleteSoftLineBackward")

        assertTrue(event.defaultPrevented)
        assertEquals(0, receivedInputCount)
        assertEquals(listOf("Unidentified Backspace 8 meta"), receivedKeys)
    }

    @Test
    fun `문단 앞까지 지우는 입력도 커서 앞의 줄을 지운다`() {
        val event = delete("deleteHardLineBackward")

        assertTrue(event.defaultPrevented)
        assertEquals(listOf("Unidentified Backspace 8 meta"), receivedKeys)
    }

    @Test
    fun `커서 뒤의 줄을 지우면 브라우저 대신 Compose가 지우게 한다`() {
        val event = delete("deleteSoftLineForward")

        assertTrue(event.defaultPrevented)
        assertEquals(0, receivedInputCount)
        assertEquals(listOf("Unidentified KeyK 75 ctrl"), receivedKeys)
    }

    @Test
    fun `조합이 끝난 글자를 처리한 뒤에 줄을 지운다`() {
        field.dispatchEvent(createInput("deleteSoftLineBackward"))
        assertEquals(emptyList(), receivedKeys)

        frames.removeFirst()()
        assertEquals(emptyList(), receivedKeys)

        frames.removeFirst()()
        assertEquals(1, receivedKeys.size)
    }

    @Test
    fun `Compose가 처리하는 지우기와 입력은 그대로 넘긴다`() {
        val inputTypes = listOf(
            "deleteContentBackward",
            "deleteWordBackward",
            "deleteContentForward",
            "deleteWordForward",
            "deleteHardLineForward",
            "insertText"
        )

        inputTypes.forEach { inputType -> assertFalse(delete(inputType).defaultPrevented) }

        assertEquals(inputTypes.size, receivedInputCount)
        assertEquals(emptyList(), receivedKeys)
    }

    @Test
    fun `Control과 H를 누르면 두 번 지워지지 않게 넘기지 않는다`() {
        pressKey(KeyboardEventInit(key = "h", code = "KeyH", ctrlKey = true))

        assertEquals(emptyList(), receivedKeys)
    }

    @Test
    fun `H만 누르거나 다른 키와 함께 누르면 그대로 넘긴다`() {
        pressKey(KeyboardEventInit(key = "h", code = "KeyH"))
        pressKey(KeyboardEventInit(key = "h", code = "KeyH", ctrlKey = true, metaKey = true))
        pressKey(KeyboardEventInit(key = "h", code = "KeyH", ctrlKey = true, altKey = true))
        pressKey(KeyboardEventInit(key = "k", code = "KeyK", ctrlKey = true))

        assertEquals(4, receivedKeys.size)
    }

    private fun delete(inputType: String): Event {
        val event = createInput(inputType)
        field.dispatchEvent(event)
        while (frames.isNotEmpty()) frames.removeFirst()()
        return event
    }

    private fun pressKey(init: KeyboardEventInit) {
        field.dispatchEvent(KeyboardEvent("keydown", init))
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun createInput(inputType: String): Event = js(
    """new InputEvent("beforeinput", {
        inputType: inputType,
        bubbles: true,
        cancelable: true
    })"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun describeKey(event: Event): String = js(
    """[event.key, event.code, event.keyCode, event.metaKey && "meta", event.ctrlKey && "ctrl"]
        .filter(Boolean)
        .join(" ")"""
)