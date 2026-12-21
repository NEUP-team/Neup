package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.repository.PostRepository

class ReadReactionUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(reactionId: Long): Result<Unit> =
        postRepository.readReaction(reactionId)
}