package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetReactionsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<List<PostReactionBoard>> = postRepository.getReactions()
}