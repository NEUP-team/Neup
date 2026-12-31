package com.neup.presentation.ui.component

import androidx.compose.ui.text.input.ImeAction
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.events.KeyboardEventInit
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebTextInputTest {
    private val texts = mutableListOf<String>()
    private var submitCount = 0
    private val elements = mutableListOf<HTMLElement>()

    @AfterTest
    fun tearDown() {
        elements.forEach { element -> element.remove() }
    }

    @Test
    fun `입력한 글자를 알린다`() {
        val input = createInput()

        type(input = input, text = "뜨개질", caret = 3)

        assertEquals(listOf("뜨개질"), texts)
    }

    @Test
    fun `한도를 넘게 들어온 글자를 칸에서도 자른다`() {
        val input = createInput(maxLength = 3)

        type(input = input, text = "뜨개질하기", caret = 5)

        assertEquals("뜨개질", valueOf(input.element))
        assertEquals(listOf("뜨개질"), texts)
    }

    @Test
    fun `숫자 칸에서 다른 글자를 빼고 커서 자리를 지킨다`() {
        val input = createInput(isDigitsOnly = true)

        type(input = input, text = "1a2", caret = 2)

        assertEquals("12", valueOf(input.element))
        assertEquals(1, caretOf(input.element))
        assertEquals(listOf("12"), texts)
    }

    @Test
    fun `글자를 조합하는 동안에는 칸의 글자를 바꾸지 않는다`() {
        val input = createInput(maxLength = 2)
        input.element.dispatchEvent(Event("compositionstart"))

        type(input = input, text = "최애ㅇ", caret = 3)
        input.setText("다른 글")

        assertEquals("최애ㅇ", valueOf(input.element))
        assertEquals(listOf("최애"), texts)
    }

    @Test
    fun `조합이 끝나면 한도를 넘은 글자를 자른다`() {
        val input = createInput(maxLength = 2)
        input.element.dispatchEvent(Event("compositionstart"))
        type(input = input, text = "최애ㅇ", caret = 3)

        input.element.dispatchEvent(Event("compositionend"))

        assertEquals("최애", valueOf(input.element))
        assertEquals("최애", texts.last())
    }

    @Test
    fun `밖에서 바꾼 글자를 칸에 넣는다`() {
        val input = createInput()
        type(input = input, text = "최애", caret = 2)

        input.setText("")

        assertEquals("", valueOf(input.element))
        assertEquals(listOf("최애"), texts)
    }

    @Test
    fun `이미 같은 글자면 커서를 옮기지 않는다`() {
        val input = createInput()
        type(input = input, text = "나의 최애", caret = 2)

        input.setText("나의 최애")

        assertEquals(2, caretOf(input.element))
    }

    @Test
    fun `한 줄 칸에서 Enter를 누르면 한 번 보낸다`() {
        val input = createInput()

        press(input = input, type = "keydown")
        press(input = input, type = "keyup")

        assertEquals(1, submitCount)
    }

    @Test
    fun `Enter를 누르고 있어도 한 번만 보낸다`() {
        val input = createInput()

        press(input = input, type = "keydown")
        press(input = input, type = "keydown", isRepeat = true)

        assertEquals(1, submitCount)
    }

    @Test
    fun `조합을 끝내는 Enter 하나만 와도 손을 뗄 때 보낸다`() {
        val input = createInput()

        press(input = input, type = "keydown", isComposing = true)
        assertEquals(0, submitCount)
        press(input = input, type = "keyup")

        assertEquals(1, submitCount)
    }

    @Test
    fun `조합을 끝내는 Enter 뒤에 Enter가 또 와도 한 번만 보낸다`() {
        val input = createInput()

        press(input = input, type = "keydown", isComposing = true)
        press(input = input, type = "keydown")
        press(input = input, type = "keyup")

        assertEquals(1, submitCount)
    }

    @Test
    fun `여러 줄 칸에서는 Enter를 보내기로 쓰지 않는다`() {
        val input = createInput(isSingleLine = false)

        val isDefaultKept = press(input = input, type = "keydown")

        assertTrue(isDefaultKept)
        assertEquals(0, submitCount)
    }

    @Test
    fun `다른 글자 키는 보내지 않는다`() {
        val input = createInput()

        val isDefaultKept = press(input = input, type = "keydown", key = "a")

        assertTrue(isDefaultKept)
        assertEquals(0, submitCount)
    }

    @Test
    fun `쓸 수 없게 했다가 다시 쓸 수 있게 한다`() {
        val input = createInput()

        input.setEnabled(false)
        assertTrue(input.element.hasAttribute("disabled"))

        input.setEnabled(true)
        assertFalse(input.element.hasAttribute("disabled"))
    }

    @Test
    fun `키보드의 Enter 이름을 하는 일에 맞춘다`() {
        val input = createInput()

        val hints = listOf(ImeAction.Search, ImeAction.Go).map { imeAction ->
            input.setSubmit(imeAction = imeAction, onSubmit = {})
            input.element.getAttribute("enterkeyhint")
        }

        assertEquals(listOf<String?>("search", "go"), hints)
    }

    @Test
    fun `할 일이 없는 칸은 Enter를 눌러도 보내지 않는다`() {
        val input = createInput()
        input.setSubmit(imeAction = ImeAction.Go, onSubmit = null)

        press(input = input, type = "keydown")

        assertEquals("enter", input.element.getAttribute("enterkeyhint"))
        assertEquals(0, submitCount)
    }

    @Test
    fun `포커스를 뺀다`() {
        val input = createInput()
        input.element.focus()

        input.blur()

        assertFalse(document.activeElement === input.element)
    }

    @Test
    fun `여러 줄 칸은 글이 길어지면 높이가 늘어난다`() {
        val input = createInput(isSingleLine = false)
        type(input = input, text = "한 줄", caret = 3)
        val oneLineHeight = input.contentHeight

        type(input = input, text = "한 줄\n두 줄\n세 줄", caret = 11)

        assertTrue(input.contentHeight > oneLineHeight)
    }

    private fun createInput(
        isSingleLine: Boolean = true,
        maxLength: Int? = null,
        isDigitsOnly: Boolean = false
    ): WebTextInput {
        val input = WebTextInput(
            isSingleLine = isSingleLine,
            maxLength = maxLength,
            isDigitsOnly = isDigitsOnly,
            onTextChange = { text -> texts.add(text) }
        )
        input.setSubmit(imeAction = ImeAction.Go, onSubmit = { submitCount++ })
        document.body?.appendChild(input.element)
        elements.add(input.element)
        return input
    }

    private fun type(input: WebTextInput, text: String, caret: Int) {
        input.element.focus()
        fill(field = input.element, text = text, caret = caret)
        input.element.dispatchEvent(Event("input"))
    }

    private fun press(
        input: WebTextInput,
        type: String,
        key: String = "Enter",
        isComposing: Boolean = false,
        isRepeat: Boolean = false
    ): Boolean {
        val init = KeyboardEventInit(
            key = key,
            repeat = isRepeat,
            isComposing = isComposing,
            cancelable = true
        )
        return input.element.dispatchEvent(KeyboardEvent(type, init))
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun fill(field: HTMLElement, text: String, caret: Int): Unit =
    js("{ field.value = text; field.setSelectionRange(caret, caret); }")

@OptIn(ExperimentalWasmJsInterop::class)
private fun valueOf(field: HTMLElement): String = js("field.value")

@OptIn(ExperimentalWasmJsInterop::class)
private fun caretOf(field: HTMLElement): Int = js("field.selectionStart")