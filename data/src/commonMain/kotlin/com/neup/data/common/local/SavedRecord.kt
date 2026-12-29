package com.neup.data.common.local

internal expect fun getSavedRecord(key: String): String?

internal expect fun saveRecord(key: String, value: String)

internal expect fun clearSavedRecord(key: String)