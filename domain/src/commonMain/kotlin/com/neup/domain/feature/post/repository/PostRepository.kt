package com.neup.domain.feature.post.repository

import com.neup.domain.feature.post.model.PostBoard

interface PostRepository {
    suspend fun getPosts(): Result<List<PostBoard>>
}