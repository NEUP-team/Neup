package com.neup.data.feature.auth.local

internal expect fun hasSavedLoginRecord(): Boolean

internal expect fun saveLoginRecord()

internal expect fun clearLoginRecord()