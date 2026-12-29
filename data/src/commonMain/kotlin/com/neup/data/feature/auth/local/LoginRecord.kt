package com.neup.data.feature.auth.local

import com.neup.data.common.local.clearSavedRecord
import com.neup.data.common.local.getSavedRecord
import com.neup.data.common.local.saveRecord

private const val LOGIN_RECORD_KEY = "neup.hasLoggedIn"
private const val LOGIN_RECORD_VALUE = "true"

internal fun hasSavedLoginRecord(): Boolean = getSavedRecord(LOGIN_RECORD_KEY) != null

internal fun saveLoginRecord() = saveRecord(LOGIN_RECORD_KEY, LOGIN_RECORD_VALUE)

internal fun clearLoginRecord() = clearSavedRecord(LOGIN_RECORD_KEY)