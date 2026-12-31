package com.neup.presentation

import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.ui.model.ViolatedRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RestrictionGuideTest {
    private val notice = RestrictionNotice(
        type = RestrictionType.ACCOUNT_SUSPENDED,
        violatedRule = ViolatedRule.SPAM
    )

    @Test
    fun `안내를 열고 닫을 수 있다`() {
        val restrictionGuide = RestrictionGuide()
        assertNull(restrictionGuide.notice.value)

        restrictionGuide.show(notice)
        assertEquals(notice, restrictionGuide.notice.value)

        restrictionGuide.hide()
        assertNull(restrictionGuide.notice.value)
    }

    @Test
    fun `안내가 떠 있을 때 다른 안내가 오면 나중 것을 보여 준다`() {
        val restrictionGuide = RestrictionGuide()
        val nextNotice = notice.copy(violatedRule = ViolatedRule.UNKNOWN)

        restrictionGuide.show(notice)
        restrictionGuide.show(nextNotice)

        assertEquals(nextNotice, restrictionGuide.notice.value)
    }
}