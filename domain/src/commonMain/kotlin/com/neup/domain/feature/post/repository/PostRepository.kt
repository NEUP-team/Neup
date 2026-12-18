package com.neup.domain.feature.post.repository

import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostDetailBoard

interface PostRepository {
    suspend fun getPosts(category: String?, hook: String?): Result<List<PostBoard>>

    suspend fun getPostDetail(postId: Long): Result<PostDetailBoard?>
}