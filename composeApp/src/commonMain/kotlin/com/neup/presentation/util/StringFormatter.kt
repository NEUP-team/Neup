package com.neup.presentation.util

private const val DIGIT_GROUP_SIZE = 3
private const val DIGIT_GROUP_SEPARATOR = ","

fun formatCount(count: Int): String =
    count.toString()
        .reversed()
        .chunked(DIGIT_GROUP_SIZE)
        .joinToString(separator = DIGIT_GROUP_SEPARATOR)
        .reversed()