package com.neup.presentation.ui.model

import kotlin.test.Test
import kotlin.test.assertEquals

class PostTypesTest {
    @Test
    fun `서버가 보내는 이름을 그대로 읽는다`() {
        PostCategory.entries.forEach { category ->
            assertEquals(category, PostCategory.from(category.name))
        }
        PostHook.entries.forEach { hook -> assertEquals(hook, PostHook.from(hook.name)) }
        PostGuideFormat.entries.forEach { format ->
            assertEquals(format, PostGuideFormat.from(format.name))
        }
    }

    @Test
    fun `모르는 이름이나 빈 값은 알 수 없음으로 읽는다`() {
        listOf("", "hobby", "NEW_VALUE").forEach { value ->
            assertEquals(PostCategory.UNKNOWN, PostCategory.from(value))
            assertEquals(PostHook.UNKNOWN, PostHook.from(value))
            assertEquals(PostGuideFormat.UNKNOWN, PostGuideFormat.from(value))
        }
    }
}