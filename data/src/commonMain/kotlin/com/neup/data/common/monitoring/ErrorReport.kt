package com.neup.data.common.monitoring

internal expect fun reportError(exception: Throwable, requestName: String)