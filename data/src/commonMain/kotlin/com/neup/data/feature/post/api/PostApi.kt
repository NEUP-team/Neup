package com.neup.data.feature.post.api

import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.post.model.BookmarkResponse
import com.neup.data.feature.post.model.CommentCreateRequest
import com.neup.data.feature.post.model.CommentListResponse
import com.neup.data.feature.post.model.CommentResponse
import com.neup.data.feature.post.model.MyCommentListResponse
import com.neup.data.feature.post.model.MyReportListResponse
import com.neup.data.feature.post.model.PostDetailResponse
import com.neup.data.feature.post.model.PostListResponse
import com.neup.data.feature.post.model.PostPageResponse
import com.neup.data.feature.post.model.PostRequest
import com.neup.data.feature.post.model.PostStatsResponse
import com.neup.data.feature.post.model.ReactionListResponse
import com.neup.data.feature.post.model.ReportCreateRequest
import com.neup.data.feature.post.model.ThanksResponse
import com.neup.data.feature.post.model.UnseenReactionCountResponse
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class PostApi(private val httpClient: NeupHttpClient) {
    internal suspend fun getPosts(
        accessToken: String?,
        category: String?,
        hooks: List<String>,
        keyword: String?,
        page: Int,
        size: Int
    ): PostPageResponse =
        httpClient.client.get("/api/v1/posts") {
            accessToken?.let { bearerAuth(it) }
            parameter("category", category)
            hooks.forEach { hook -> parameter("hook", hook) }
            parameter("keyword", keyword)
            parameter("page", page)
            parameter("size", size)
        }.body()

    internal suspend fun getMyPosts(
        accessToken: String,
        cursor: String?,
        size: Int
    ): PostListResponse =
        httpClient.client.get("/api/v1/users/me/posts") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getRelatedPosts(
        accessToken: String?,
        postId: Long,
        cursor: String?,
        size: Int
    ): PostListResponse =
        httpClient.client.get("/api/v1/posts/$postId/related-posts") {
            accessToken?.let { bearerAuth(it) }
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getPostDetail(accessToken: String?, postId: Long): PostDetailResponse =
        httpClient.client.get("/api/v1/posts/$postId") {
            accessToken?.let { bearerAuth(it) }
        }.body()

    internal suspend fun getMyStats(accessToken: String): PostStatsResponse =
        httpClient.client.get("/api/v1/users/me/stats") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun createPost(accessToken: String, request: PostRequest): PostDetailResponse =
        httpClient.client.post("/api/v1/posts") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun updatePost(
        accessToken: String,
        postId: Long,
        request: PostRequest
    ): PostDetailResponse =
        httpClient.client.put("/api/v1/posts/$postId") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun deletePost(accessToken: String, postId: Long) {
        httpClient.client.delete("/api/v1/posts/$postId") {
            bearerAuth(accessToken)
        }
    }

    internal suspend fun getComments(
        accessToken: String?,
        postId: Long,
        cursor: String?,
        size: Int
    ): CommentListResponse =
        httpClient.client.get("/api/v1/posts/$postId/comments") {
            accessToken?.let { bearerAuth(it) }
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getMyComments(
        accessToken: String,
        cursor: String?,
        size: Int
    ): MyCommentListResponse =
        httpClient.client.get("/api/v1/users/me/comments") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getComment(
        accessToken: String?,
        postId: Long,
        commentId: Long
    ): CommentResponse =
        httpClient.client.get("/api/v1/posts/$postId/comments/$commentId") {
            accessToken?.let { bearerAuth(it) }
        }.body()

    internal suspend fun createComment(
        accessToken: String,
        postId: Long,
        request: CommentCreateRequest
    ): CommentResponse =
        httpClient.client.post("/api/v1/posts/$postId/comments") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    internal suspend fun deleteComment(
        accessToken: String,
        postId: Long,
        commentId: Long
    ) {
        httpClient.client.delete("/api/v1/posts/$postId/comments/$commentId") {
            bearerAuth(accessToken)
        }
    }

    internal suspend fun sendThanks(accessToken: String, postId: Long): ThanksResponse =
        httpClient.client.post("/api/v1/posts/$postId/thanks") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun cancelThanks(accessToken: String, postId: Long): ThanksResponse =
        httpClient.client.delete("/api/v1/posts/$postId/thanks") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun getThankedPosts(
        accessToken: String,
        cursor: String?,
        size: Int
    ): PostListResponse =
        httpClient.client.get("/api/v1/users/me/thanks") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getBookmarkedPosts(
        accessToken: String,
        cursor: String?,
        size: Int
    ): PostListResponse =
        httpClient.client.get("/api/v1/users/me/bookmarks") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun addBookmark(accessToken: String, postId: Long): BookmarkResponse =
        httpClient.client.post("/api/v1/posts/$postId/bookmarks") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun removeBookmark(accessToken: String, postId: Long): BookmarkResponse =
        httpClient.client.delete("/api/v1/posts/$postId/bookmarks") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun getReactions(
        accessToken: String,
        cursor: String?,
        size: Int
    ): ReactionListResponse =
        httpClient.client.get("/api/v1/users/me/reactions") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun getUnseenReactionCount(accessToken: String): UnseenReactionCountResponse =
        httpClient.client.get("/api/v1/users/me/reactions/unseen-count") {
            bearerAuth(accessToken)
        }.body()

    internal suspend fun readReaction(accessToken: String, reactionId: Long) {
        httpClient.client.post("/api/v1/users/me/reactions/$reactionId/read") {
            bearerAuth(accessToken)
        }
    }

    internal suspend fun markReactionsSeen(accessToken: String) {
        httpClient.client.post("/api/v1/users/me/reactions/seen") {
            bearerAuth(accessToken)
        }
    }

    internal suspend fun getMyReports(
        accessToken: String,
        cursor: String?,
        size: Int
    ): MyReportListResponse =
        httpClient.client.get("/api/v1/users/me/reports") {
            bearerAuth(accessToken)
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()

    internal suspend fun reportPost(
        accessToken: String,
        postId: Long,
        request: ReportCreateRequest
    ) {
        httpClient.client.post("/api/v1/posts/$postId/reports") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    internal suspend fun reportComment(
        accessToken: String,
        postId: Long,
        commentId: Long,
        request: ReportCreateRequest
    ) {
        httpClient.client.post("/api/v1/posts/$postId/comments/$commentId/reports") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }
}