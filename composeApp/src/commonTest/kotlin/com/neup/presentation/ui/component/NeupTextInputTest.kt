package com.neup.presentation.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals

class NeupTextInputTest {
    @Test
    fun `한도가 없으면 글자를 그대로 둔다`() {
        assertEquals("나의 최애 1", "나의 최애 1".toAllowedInput(maxLength = null, isDigitsOnly = false))
    }

    @Test
    fun `빈 글자는 그대로 둔다`() {
        assertEquals("", "".toAllowedInput(maxLength = 3, isDigitsOnly = true))
    }

    @Test
    fun `한도에 딱 맞는 글자는 그대로 둔다`() {
        assertEquals("뜨개질", "뜨개질".toAllowedInput(maxLength = 3, isDigitsOnly = false))
    }

    @Test
    fun `한도를 넘은 글자는 뒤에서 자른다`() {
        assertEquals("뜨개질", "뜨개질하기".toAllowedInput(maxLength = 3, isDigitsOnly = false))
    }

    @Test
    fun `숫자만 받으면 다른 글자를 뺀다`() {
        assertEquals("12", "1쪽 2a".toAllowedInput(maxLength = null, isDigitsOnly = true))
    }

    @Test
    fun `숫자가 아닌 글자를 먼저 빼고 한도를 센다`() {
        assertEquals("123", "가1나2다34".toAllowedInput(maxLength = 3, isDigitsOnly = true))
    }

    @Test
    fun `전각 숫자는 숫자로 보지 않는다`() {
        assertEquals("", "１２".toAllowedInput(maxLength = null, isDigitsOnly = true))
    }
}