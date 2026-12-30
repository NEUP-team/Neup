package com.neup.presentation.util

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.Node
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.events.KeyboardEventInit
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val showLastEmptyLineOnce by lazy { showLastEmptyLine() }

class EnterGuardTest {
    private val frames = ArrayDeque<() -> Unit>()
    private val guard = EnterGuard { onFrame -> frames.addLast(onFrame) }
    private val receivedInputs = mutableListOf<String>()
    private var receivedKeyCount = 0
    private lateinit var multiLineField: HTMLElement
    private lateinit var singleLineField: HTMLElement

    @BeforeTest
    fun setUp() {
        showLastEmptyLineOnce
        multiLineField = createField("div")
        singleLineField = createField("span")
    }

    @AfterTest
    fun tearDown() {
        multiLineField.remove()
        singleLineField.remove()
    }

    @Test
    fun `글자 끝에서 줄을 바꾸면 마지막 빈 줄이 보이게 줄바꿈을 하나 더 둔다`() {
        breakLine(text = "최애", start = 2, end = 2)

        assertEquals("최애\n\n", multiLineField.textContent)
        assertEquals(listOf("\n 2-2"), receivedInputs)
    }

    @Test
    fun `글자 가운데에서 줄을 바꾼다`() {
        breakLine(text = "최애", start = 1, end = 1)

        assertEquals("최\n애", multiLineField.textContent)
        assertEquals(listOf("\n 1-1"), receivedInputs)
    }

    @Test
    fun `고른 글자를 줄바꿈으로 바꾼다`() {
        breakLine(text = "나의 최애", start = 2, end = 3)

        assertEquals("나의\n최애", multiLineField.textContent)
        assertEquals(listOf("\n 2-3"), receivedInputs)
    }

    @Test
    fun `빈 칸에서 줄을 바꾼다`() {
        guard.attach(multiLineField)
        pressLineBreak(field = multiLineField, node = multiLineField, start = 0, end = 0)

        assertEquals("\n\n", multiLineField.textContent)
        assertEquals(listOf("\n 0-0"), receivedInputs)
    }

    @Test
    fun `마지막 빈 줄에서 다시 줄을 바꾼다`() {
        breakLine(text = "최애", start = 2, end = 2)
        pressLineBreak(
            field = multiLineField,
            node = checkNotNull(multiLineField.firstChild),
            start = 3,
            end = 3
        )

        assertEquals("최애\n\n\n", multiLineField.textContent)
        assertEquals(listOf("\n 2-2", "\n 3-3"), receivedInputs)
    }

    @Test
    fun `줄바꿈으로 끝나는 글자를 넣으면 줄바꿈을 하나 더 둔다`() {
        multiLineField.textContent = "최애\n"

        assertEquals("최애\n\n", multiLineField.textContent)
    }

    @Test
    fun `줄바꿈으로 끝나지 않는 글자는 그대로 넣는다`() {
        multiLineField.textContent = "나의\n최애"

        assertEquals("나의\n최애", multiLineField.textContent)
    }

    @Test
    fun `입력 칸이 아닌 요소에는 줄바꿈을 더하지 않는다`() {
        val element = document.createElement("div") as HTMLElement

        element.textContent = "최애\n"

        assertEquals("최애\n", element.textContent)
    }

    @Test
    fun `여러 줄 칸의 Enter 키는 두 번 처리되지 않게 넘기지 않는다`() {
        assertEquals(0, pressKey(field = multiLineField, key = "Enter", hasCtrl = false))
    }

    @Test
    fun `여러 줄 칸의 다른 키와 단축키는 그대로 넘긴다`() {
        assertEquals(1, pressKey(field = multiLineField, key = "a", hasCtrl = false))
        assertEquals(1, pressKey(field = multiLineField, key = "Enter", hasCtrl = true))
    }

    @Test
    fun `한 줄 칸의 Enter 키는 그대로 넘긴다`() {
        assertEquals(1, pressKey(field = singleLineField, key = "Enter", hasCtrl = false))
    }

    @Test
    fun `한 줄 칸에서 글자 조합을 끝내며 누른 Enter를 한 번 다시 보낸다`() {
        guard.attach(singleLineField)
        guard.onCompositionEnd()
        pressLineBreak(field = singleLineField, node = singleLineField, start = 0, end = 0)
        assertEquals(0, receivedKeyCount)

        runAllFrames()

        assertEquals(1, receivedKeyCount)
        assertEquals("", singleLineField.textContent)
    }

    @Test
    fun `한 줄 칸에서 조합이 끝난 뒤 따로 누른 Enter는 다시 보내지 않는다`() {
        guard.attach(singleLineField)
        guard.onCompositionEnd()
        runAllFrames()
        pressLineBreak(field = singleLineField, node = singleLineField, start = 0, end = 0)

        runAllFrames()

        assertEquals(0, receivedKeyCount)
    }

    @Test
    fun `다른 칸으로 옮기면 앞 칸의 줄바꿈을 처리하지 않는다`() {
        guard.attach(multiLineField)
        guard.attach(singleLineField)

        pressLineBreak(field = multiLineField, node = multiLineField, start = 0, end = 0)

        assertEquals("", multiLineField.textContent)
    }

    private fun createField(tagName: String): HTMLElement {
        val element = document.createElement(tagName) as HTMLElement
        element.classList.add("compose-backing-field")
        element.addEventListener("beforeinput", { event ->
            if (!isLineBreak(event)) receivedInputs += describeInput(event)
        })
        element.addEventListener("keydown", { receivedKeyCount++ })
        checkNotNull(document.body).appendChild(element)
        return element
    }

    private fun breakLine(text: String, start: Int, end: Int) {
        multiLineField.textContent = text
        guard.attach(multiLineField)
        val textNode = checkNotNull(multiLineField.firstChild)
        pressLineBreak(field = multiLineField, node = textNode, start = start, end = end)
    }

    private fun pressKey(field: HTMLElement, key: String, hasCtrl: Boolean): Int {
        val event = KeyboardEvent("keydown", KeyboardEventInit(key = key, ctrlKey = hasCtrl))
        val listener: (Event) -> Unit = { passed ->
            guard.onKeyDown(passed as KeyboardEvent, field)
        }
        document.addEventListener("keydown", listener, true)
        val countBefore = receivedKeyCount
        field.dispatchEvent(event)
        document.removeEventListener("keydown", listener, true)
        return receivedKeyCount - countBefore
    }

    private fun runAllFrames() {
        while (frames.isNotEmpty()) frames.removeFirst()()
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun pressLineBreak(field: HTMLElement, node: Node, start: Int, end: Int): Unit = js(
    """{
        const event = new InputEvent("beforeinput", {
            inputType: "insertParagraph",
            bubbles: true,
            cancelable: true
        });
        Object.defineProperty(event, "getTargetRanges", {
            value: () => [{
                startContainer: node, startOffset: start, endContainer: node, endOffset: end
            }]
        });
        field.dispatchEvent(event);
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun describeInput(event: Event): String = js(
    """{
        const range = event.getTargetRanges()[0];
        return event.data + " " + range.startOffset + "-" + range.endOffset;
    }"""
)