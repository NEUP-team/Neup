package com.neup.data.common.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

class NeupHttpClient {
    internal val client = HttpClient {
        expectSuccess = true

        install(ContentNegotiation) {
            json(NeupJson)
        }
    }
}