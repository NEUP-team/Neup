package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.repository.PostRepository

class MarkReactionsSeenUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<Unit> = postRepository.markReactionsSeen()
}