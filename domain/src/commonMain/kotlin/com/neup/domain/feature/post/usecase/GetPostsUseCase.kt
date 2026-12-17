package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(category: String?, hook: String?): Result<List<PostBoard>> =
        postRepository.getPosts(category, hook)
}