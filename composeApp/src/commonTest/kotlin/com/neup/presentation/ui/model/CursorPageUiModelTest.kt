package com.neup.presentation.ui.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CursorPageUiModelTest {
    @Test
    fun `다음 위치가 있을 때만 더 있는 것으로 본다`() {
        assertTrue(CursorPageUiModel(items = emptyList<Long>(), nextCursor = "4").hasNext)
        assertFalse(CursorPageUiModel(items = listOf(1L), nextCursor = null).hasNext)
    }

    @Test
    fun `빈 목록을 붙이면 항목은 그대로이고 다음 위치만 바뀐다`() {
        val firstList = CursorPageUiModel(items = listOf(5L), nextCursor = "5")
        val emptyList = CursorPageUiModel(items = emptyList<Long>(), nextCursor = null)

        assertEquals(emptyList.copy(items = listOf(5L)), firstList.append(emptyList) { id -> id })
        assertEquals(firstList, emptyList.append(firstList) { id -> id })
    }

    @Test
    fun `다음 목록에 겹치는 항목이 있으면 한 번만 넣는다`() {
        val firstList = CursorPageUiModel(items = listOf(5L, 4L), nextCursor = "4")
        val nextList = CursorPageUiModel(items = listOf(4L, 3L), nextCursor = null)

        val combinedList = firstList.append(nextList) { id -> id }

        assertEquals(CursorPageUiModel(listOf(5L, 4L, 3L), nextCursor = null), combinedList)
    }
}