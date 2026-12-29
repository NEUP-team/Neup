package com.neup.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class StringFormatterTest {
    @Test
    fun `개수는 세 자리마다 쉼표를 넣는다`() {
        assertEquals("0", formatCount(0))
        assertEquals("999", formatCount(999))
        assertEquals("1,000", formatCount(1000))
        assertEquals("1,234,567", formatCount(1234567))
    }

    @Test
    fun `남은 시간은 날과 시간으로 나눈다`() {
        assertEquals(remainingTime(days = 30), 30.days.toRemainingTime())
        assertEquals(remainingTime(days = 28, hours = 8), (28.days + 8.hours).toRemainingTime())
        assertEquals(remainingTime(days = 1), 24.hours.toRemainingTime())
        assertEquals(remainingTime(hours = 23), 23.hours.toRemainingTime())
        assertEquals(remainingTime(hours = 1), 1.hours.toRemainingTime())
    }

    @Test
    fun `한 시간이 넘으면 나머지를 시간으로 올린다`() {
        assertEquals(remainingTime(hours = 2), (1.hours + 1.seconds).toRemainingTime())
        assertEquals(remainingTime(days = 1), (23.hours + 1.minutes).toRemainingTime())
        assertEquals(remainingTime(days = 1, hours = 1), (24.hours + 1.minutes).toRemainingTime())
    }

    @Test
    fun `한 시간이 안 남으면 분으로 올린다`() {
        assertEquals(remainingTime(hours = 1), (59.minutes + 1.seconds).toRemainingTime())
        assertEquals(remainingTime(minutes = 59), 59.minutes.toRemainingTime())
        assertEquals(remainingTime(minutes = 30), (29.minutes + 1.seconds).toRemainingTime())
        assertEquals(remainingTime(minutes = 1), 1.seconds.toRemainingTime())
    }

    @Test
    fun `이미 지난 때는 1분으로 본다`() {
        assertEquals(remainingTime(minutes = 1), 0.seconds.toRemainingTime())
        assertEquals(remainingTime(minutes = 1), (-5).minutes.toRemainingTime())
    }

    private fun remainingTime(
        days: Long = 0,
        hours: Long = 0,
        minutes: Long = 0
    ): RemainingTime = RemainingTime(days = days, hours = hours, minutes = minutes)
}