package com.neup.data.common.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

private const val REQUEST_TIMEOUT_MILLIS = 40_000L

class NeupHttpClient internal constructor(internal val client: HttpClient) {
    constructor() : this(HttpClient { configureNeupClient() })
}

internal fun HttpClientConfig<*>.configureNeupClient() {
    expectSuccess = true

    install(ContentNegotiation) {
        json(NeupJson)
    }

    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
    }
}