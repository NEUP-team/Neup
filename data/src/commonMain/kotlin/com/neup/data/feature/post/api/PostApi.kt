package com.neup.data.feature.post.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.post.model.PostPageResponse
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class PostApi(private val httpClient: NeupHttpClient) {
    internal suspend fun getPosts(
        category: String?,
        hook: String?,
        page: Int,
        size: Int
    ): PostPageResponse =
        httpClient.client.get("/api/v1/posts") {
            parameter("category", category)
            parameter("hook", hook)
            parameter("page", page)
            parameter("size", size)
        }.body()
}