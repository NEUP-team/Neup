package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostCreateBoard
import com.neup.domain.feature.post.repository.PostRepository

class CreatePostUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(post: PostCreateBoard): Result<Long> =
        postRepository.createPost(post)
}