package com.neup.presentation.util

private val firstSentenceRegex = Regex("""^.*?(?:[.!?…]+(?=\s)|(?=\n)|$)""")

fun String.firstSentence(): String = firstSentenceRegex.find(trim())?.value ?: trim()

fun String.afterFirstSentence(): String = trim().removePrefix(firstSentence()).trim()