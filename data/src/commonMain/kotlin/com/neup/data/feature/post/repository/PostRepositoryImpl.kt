package com.neup.data.feature.post.repository

import com.neup.data.feature.post.fake.FakePostData
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class PostRepositoryImpl : PostRepository {
    override suspend fun getPosts(): Result<List<PostBoard>> = Result.success(FakePostData.posts)
}