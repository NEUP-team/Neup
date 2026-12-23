package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostStatsBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetMyStatsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<PostStatsBoard> = postRepository.getMyStats()
}