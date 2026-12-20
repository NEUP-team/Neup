package com.neup.presentation.util

private const val HTTPS_SCHEME = "https://"
private val schemeRegex = Regex("""^https?://""", RegexOption.IGNORE_CASE)

fun String.withHttpsScheme(): String =
    if (schemeRegex.containsMatchIn(this)) this else "$HTTPS_SCHEME$this"