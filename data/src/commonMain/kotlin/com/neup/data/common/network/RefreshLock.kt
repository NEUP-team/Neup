package com.neup.data.common.network

internal expect suspend fun <T> withRefreshLock(block: suspend () -> T): T