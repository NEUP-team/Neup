package com.neup.presentation.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals

class NeupPageBarTest {
    @Test
    fun `전체가 다섯 쪽 이하면 모두 보여 준다`() {
        assertEquals(1..1, visiblePages(page = 1, totalPages = 1))
        assertEquals(1..3, visiblePages(page = 3, totalPages = 3))
        assertEquals(1..5, visiblePages(page = 4, totalPages = 5))
    }

    @Test
    fun `지금 쪽을 가운데에 두고 다섯 쪽을 보여 준다`() {
        assertEquals(2..6, visiblePages(page = 4, totalPages = 10))
        assertEquals(6..10, visiblePages(page = 8, totalPages = 10))
    }

    @Test
    fun `처음과 끝에서는 범위를 넘지 않는다`() {
        assertEquals(1..5, visiblePages(page = 1, totalPages = 10))
        assertEquals(1..5, visiblePages(page = 3, totalPages = 10))
        assertEquals(6..10, visiblePages(page = 10, totalPages = 10))
        assertEquals(2..6, visiblePages(page = 6, totalPages = 6))
    }
}