package com.neup.presentation.util

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TextInputGuardTest {
    private val frames = ArrayDeque<() -> Unit>()
    private val guard = TextInputGuard { onFrame -> frames.addLast(onFrame) }
    private lateinit var field: HTMLElement

    @BeforeTest
    fun setUp() {
        field = createField()
    }

    @AfterTest
    fun tearDown() {
        field.remove()
    }

    @Test
    fun `입력이 없으면 글자를 바로 바꾼다`() {
        guard.onInput(field)
        runAllFrames()

        field.textContent = "최애"

        assertEquals("최애", field.textContent)
    }

    @Test
    fun `처리하지 않은 입력이 있으면 늦게 온 글자로 덮어쓰지 않는다`() {
        guard.onInput(field)
        typeInBrowser("좋아해 ")

        field.textContent = "좋아해"

        assertEquals("좋아해 ", field.textContent)
    }

    @Test
    fun `입력을 처리한 뒤 온 새 글자는 그대로 넣는다`() {
        guard.onInput(field)
        typeInBrowser("좋아해 ")
        field.textContent = "좋아해"
        runNextFrame()

        field.textContent = "좋아해 너"
        runAllFrames()

        assertEquals("좋아해 너", field.textContent)
    }

    @Test
    fun `새 글자가 오지 않으면 미룬 글자를 넣는다`() {
        guard.onInput(field)
        typeInBrowser("열두 글자를 넘긴 닉네임")
        field.textContent = "열두 글자"

        runAllFrames()

        assertEquals("열두 글자", field.textContent)
    }

    @Test
    fun `미룬 사이 다시 입력하면 앞에서 미룬 글자를 넣지 않는다`() {
        guard.onInput(field)
        typeInBrowser("가 ")
        field.textContent = "가"
        runNextFrame()
        guard.onInput(field)
        typeInBrowser("가 나")

        runAllFrames()

        assertEquals("가 나", field.textContent)
    }

    @Test
    fun `같은 프레임에 여러 번 입력해도 프레임을 한 번만 기다린다`() {
        guard.onInput(field)
        guard.onInput(field)
        guard.onInput(field)

        assertEquals(1, frames.size)
    }

    @Test
    fun `처리하지 않은 입력이 있으면 커서를 옮기지 않는다`() {
        guard.onInput(field)

        assertTrue(guard.deferSelection(node = field, start = 0, end = 11))
    }

    @Test
    fun `입력을 처리한 뒤에는 커서를 옮긴다`() {
        guard.onInput(field)
        runNextFrame()

        assertFalse(guard.deferSelection(node = field, start = 0, end = 0))
    }

    @Test
    fun `글자보다 긴 커서 위치를 미뤄도 오류가 나지 않는다`() {
        typeInBrowser("a")
        guard.onInput(field)
        val textNode = checkNotNull(field.firstChild)
        guard.deferSelection(node = textNode, start = 0, end = 11)

        runAllFrames()

        assertEquals("a", field.textContent)
    }

    @Test
    fun `다른 요소의 커서는 막지 않는다`() {
        val otherField = createField()
        guard.onInput(field)

        assertFalse(guard.deferSelection(node = otherField, start = 0, end = 0))

        otherField.remove()
    }

    @Test
    fun `다른 입력 칸으로 옮기면 앞 칸에서 미룬 글자를 넣지 않는다`() {
        val nextField = createField()
        guard.onInput(field)
        field.textContent = "앞 칸"
        guard.onInput(nextField)

        runAllFrames()

        assertEquals("", nextField.textContent)
        nextField.remove()
    }

    @Test
    fun `입력 칸이 사라졌으면 미룬 글자를 넣지 않는다`() {
        guard.onInput(field)
        field.textContent = "최애"
        field.remove()

        runAllFrames()

        assertEquals("", field.textContent)
    }

    private fun createField(): HTMLElement {
        val element = document.createElement("span") as HTMLElement
        checkNotNull(document.body).appendChild(element)
        return element
    }

    private fun typeInBrowser(text: String) {
        field.firstChild?.let(field::removeChild)
        field.appendChild(document.createTextNode(text))
    }

    private fun runNextFrame() {
        val currentFrames = frames.toList()
        frames.clear()
        currentFrames.forEach { onFrame -> onFrame() }
    }

    private fun runAllFrames() {
        while (frames.isNotEmpty()) runNextFrame()
    }
}