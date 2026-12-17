package com.neup.data.feature.post.repository

import com.neup.data.feature.post.fake.FakePostData
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class PostRepositoryImpl : PostRepository {
    override suspend fun getPosts(category: String?, hook: String?): Result<List<PostBoard>> {
        val posts = FakePostData.posts.filter { post ->
            val isCategoryMatched = category == null || post.category == category
            val isHookMatched = hook == null || hook in post.hooks

            isCategoryMatched && isHookMatched
        }

        return Result.success(posts)
    }
}