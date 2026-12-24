package com.neup.data.common.network

import kotlinx.io.IOException

internal expect fun Throwable.toNetworkExceptionOrNull(): IOException?