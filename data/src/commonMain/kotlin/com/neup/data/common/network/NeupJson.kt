package com.neup.data.common.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

@OptIn(ExperimentalSerializationApi::class)
internal val NeupJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}