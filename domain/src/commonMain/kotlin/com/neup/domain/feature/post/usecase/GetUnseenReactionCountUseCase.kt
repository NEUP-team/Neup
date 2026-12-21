package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.repository.PostRepository

class GetUnseenReactionCountUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<Int> = postRepository.getUnseenReactionCount()
}