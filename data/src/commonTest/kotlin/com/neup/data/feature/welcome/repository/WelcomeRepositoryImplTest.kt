package com.neup.data.feature.welcome.repository

import com.neup.data.common.local.clearSavedRecord
import com.neup.data.common.local.getSavedRecord
import com.neup.data.common.local.saveRecord
import com.neup.data.feature.auth.local.clearLoginRecord
import com.neup.data.feature.auth.local.hasSavedLoginRecord
import com.neup.data.feature.auth.local.saveLoginRecord
import com.neup.data.feature.welcome.local.getLocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WelcomeRepositoryImplTest {
    private var today = "2026-12-31"

    @BeforeTest
    fun setUp() = clearRecords()

    @AfterTest
    fun tearDown() = clearRecords()

    @Test
    fun `처음 오면 안내를 숨기지 않는다`() {
        assertFalse(createRepository().isWelcomeHidden())
    }

    @Test
    fun `닫으면 떠나기 전까지 숨기고 다시 오면 보여 준다`() {
        val repository = createRepository()

        repository.closeWelcome()

        assertTrue(repository.isWelcomeHidden())
        assertNull(getSavedRecord(WELCOME_RECORD_KEY))
        assertFalse(createRepository().isWelcomeHidden())
    }

    @Test
    fun `오늘 그만 보기를 누르면 같은 날 다시 와도 숨긴다`() {
        val repository = createRepository()

        repository.hideWelcomeToday()

        assertTrue(repository.isWelcomeHidden())
        assertTrue(createRepository().isWelcomeHidden())
    }

    @Test
    fun `해가 바뀌어도 다음 날 다시 오면 보여 준다`() {
        createRepository().hideWelcomeToday()

        today = "2027-01-01"

        assertFalse(createRepository().isWelcomeHidden())
    }

    @Test
    fun `다음 날 다시 그만 보기를 누르면 그날도 숨긴다`() {
        createRepository().hideWelcomeToday()
        today = "2027-01-01"

        createRepository().hideWelcomeToday()

        assertTrue(createRepository().isWelcomeHidden())
    }

    @Test
    fun `켜 둔 채 날이 바뀌면 다시 올 때까지 숨긴다`() {
        val repository = createRepository()
        repository.hideWelcomeToday()

        today = "2027-01-01"

        assertTrue(repository.isWelcomeHidden())
    }

    @Test
    fun `읽을 수 없는 기록이 있으면 안내를 보여 준다`() {
        listOf("", "true", "2026-12").forEach { value ->
            saveRecord(WELCOME_RECORD_KEY, value)

            assertFalse(createRepository().isWelcomeHidden())
        }
    }

    @Test
    fun `로그인 기록과 안내 기록은 서로 영향을 주지 않는다`() {
        saveLoginRecord()
        assertFalse(createRepository().isWelcomeHidden())

        createRepository().hideWelcomeToday()
        clearLoginRecord()

        assertTrue(createRepository().isWelcomeHidden())
        assertFalse(hasSavedLoginRecord())
    }

    @Test
    fun `오늘 날짜는 연월일 형식이다`() {
        val localDate = getLocalDate()

        assertTrue(Regex("\\d{4}-\\d{2}-\\d{2}").matches(localDate))
        assertEquals(localDate, getLocalDate())
    }

    private fun createRepository() = WelcomeRepositoryImpl(getToday = { today })

    private fun clearRecords() {
        clearSavedRecord(WELCOME_RECORD_KEY)
        clearLoginRecord()
    }
}