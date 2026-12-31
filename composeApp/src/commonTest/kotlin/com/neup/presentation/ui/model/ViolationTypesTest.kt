package com.neup.presentation.ui.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ViolationTypesTest {
    @Test
    fun `서버가 보내는 규칙 이름을 그대로 읽는다`() {
        val names = listOf(
            "SEXUAL",
            "ILLEGAL",
            "ABUSE",
            "SUBJECT_BASHING",
            "PERSONAL_INFO",
            "RIGHTS_VIOLATION",
            "FALSE_INFO",
            "SPAM"
        )

        names.forEach { name -> assertEquals(name, ViolatedRule.from(name).name) }
    }

    @Test
    fun `모르는 규칙이나 없는 값은 알 수 없음으로 읽는다`() {
        listOf(null, "", "spam", "NEW_RULE").forEach { value ->
            assertEquals(ViolatedRule.UNKNOWN, ViolatedRule.from(value))
        }
    }

    @Test
    fun `알 수 없는 규칙만 보여 줄 이름이 없다`() {
        val knownRules = ViolatedRule.entries - ViolatedRule.UNKNOWN

        knownRules.forEach { rule -> assertNotNull(rule.labelRes(), message = rule.name) }
        assertNull(ViolatedRule.UNKNOWN.labelRes())
    }
}