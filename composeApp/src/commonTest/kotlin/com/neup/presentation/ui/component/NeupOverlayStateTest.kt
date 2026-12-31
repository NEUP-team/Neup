package com.neup.presentation.ui.component

import androidx.compose.ui.geometry.Rect
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NeupOverlayStateTest {
    private val state = NeupOverlayState()
    private val fieldBounds = Rect(left = 0f, top = 100f, right = 300f, bottom = 150f)

    @Test
    fun `떠 있는 것이 없으면 가려지지 않는다`() {
        assertFalse(state.isCovering(bounds = fieldBounds, level = 0))
    }

    @Test
    fun `위에 뜬 것과 겹치면 가려진다`() {
        state.show(NeupOverlay(level = 1, bounds = fieldBounds))

        assertTrue(state.isCovering(bounds = fieldBounds, level = 0))
    }

    @Test
    fun `위에 뜬 것과 겹치지 않으면 가려지지 않는다`() {
        val bounds = Rect(left = 0f, top = 150f, right = 300f, bottom = 200f)
        state.show(NeupOverlay(level = 1, bounds = bounds))

        assertFalse(state.isCovering(bounds = fieldBounds, level = 0))
    }

    @Test
    fun `창 안의 입력 칸은 그 창에 가려지지 않는다`() {
        state.show(NeupOverlay(level = 1, bounds = fieldBounds))

        assertFalse(state.isCovering(bounds = fieldBounds, level = 1))
    }

    @Test
    fun `창 위에 뜬 창에는 창 안의 입력 칸도 가려진다`() {
        state.show(NeupOverlay(level = 1, bounds = fieldBounds))
        state.show(NeupOverlay(level = 2, bounds = fieldBounds))

        assertTrue(state.isCovering(bounds = fieldBounds, level = 1))
    }

    @Test
    fun `겹치던 것이 자리를 옮기면 가려지지 않는다`() {
        val overlay = NeupOverlay(level = 1, bounds = fieldBounds)
        state.show(overlay)
        overlay.moveTo(Rect(left = 0f, top = 500f, right = 300f, bottom = 550f))

        assertFalse(state.isCovering(bounds = fieldBounds, level = 0))
    }

    @Test
    fun `둘 중 하나만 닫으면 계속 가려진다`() {
        val first = NeupOverlay(level = 1, bounds = fieldBounds)
        val second = NeupOverlay(level = 1, bounds = fieldBounds)
        state.show(first)
        state.show(second)
        state.hide(first)

        assertTrue(state.isCovering(bounds = fieldBounds, level = 0))

        state.hide(second)

        assertFalse(state.isCovering(bounds = fieldBounds, level = 0))
    }
}