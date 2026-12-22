package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.repository.PostRepository

class DeletePostUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<Unit> = postRepository.deletePost(postId)
}