package com.neup.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals

class StringFormatterTest {
    @Test
    fun `개수는 세 자리마다 쉼표를 넣는다`() {
        assertEquals("0", formatCount(0))
        assertEquals("999", formatCount(999))
        assertEquals("1,000", formatCount(1000))
        assertEquals("1,234,567", formatCount(1234567))
    }
}