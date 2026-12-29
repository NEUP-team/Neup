package com.neup.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals

class UrlSchemeTest {
    @Test
    fun `http로 시작하지 않는 주소에만 https를 붙인다`() {
        assertEquals("https://example.com", "example.com".withHttpsScheme())
        assertEquals("https://example.com", "https://example.com".withHttpsScheme())
        assertEquals("HTTP://example.com", "HTTP://example.com".withHttpsScheme())
    }

    @Test
    fun `스크립트 주소는 실행되지 않는 웹 주소로 바꾼다`() {
        assertEquals("https://javascript:alert(1)", "javascript:alert(1)".withHttpsScheme())
    }
}