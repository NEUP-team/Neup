package com.neup.presentation.util

private const val FINAL_CONSONANT_COUNT = 28
private const val DIGITS_WITH_FINAL_CONSONANT = "013678"

fun String.hasFinalConsonant(): Boolean {
    val lastChar = lastOrNull { it.isLetterOrDigit() } ?: return false

    return when (lastChar) {
        in '0'..'9' -> lastChar in DIGITS_WITH_FINAL_CONSONANT
        in '가'..'힣' -> (lastChar - '가') % FINAL_CONSONANT_COUNT != 0
        else -> false
    }
}