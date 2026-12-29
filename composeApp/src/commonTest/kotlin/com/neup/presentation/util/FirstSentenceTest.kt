package com.neup.presentation.util

import kotlin.test.Test
import kotlin.test.assertEquals

class FirstSentenceTest {
    @Test
    fun `물음표와 말줄임표에서도 나눈다`() {
        assertEquals("왜 빠졌냐고요?", "왜 빠졌냐고요? 귀여워서요.".firstSentence())
        assertEquals("그냥…", "그냥… 좋아요.".firstSentence())
    }

    @Test
    fun `빈 글이면 빈 글을 돌려준다`() {
        listOf("", "   ", "\n").forEach { reason ->
            assertEquals("", reason.firstSentence())
            assertEquals("", reason.afterFirstSentence())
        }
    }

    @Test
    fun `첫 문장과 나머지로 나눈다`() {
        val reason = " 무대에 빠졌어요!! 못 나가게 됐습니다. "

        assertEquals("무대에 빠졌어요!!", reason.firstSentence())
        assertEquals("못 나가게 됐습니다.", reason.afterFirstSentence())
    }

    @Test
    fun `줄이 바뀌면 거기까지를 첫 문장으로 본다`() {
        val reason = "무대에 빠졌어요\n못 나가게 됐습니다."

        assertEquals("무대에 빠졌어요", reason.firstSentence())
        assertEquals("못 나가게 됐습니다.", reason.afterFirstSentence())
    }

    @Test
    fun `숫자 사이의 점에서는 나누지 않는다`() {
        assertEquals("평점이 9.8점이에요.", "평점이 9.8점이에요. 최고예요.".firstSentence())
    }

    @Test
    fun `한 문장뿐이면 나머지는 비어 있다`() {
        assertEquals("귀여워요", "귀여워요".firstSentence())
        assertEquals("", "귀여워요".afterFirstSentence())
    }
}