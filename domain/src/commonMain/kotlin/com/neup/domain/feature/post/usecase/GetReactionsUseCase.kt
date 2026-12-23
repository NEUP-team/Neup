package com.neup.domain.feature.post.usecase

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetReactionsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        cursor: String? = null,
        size: Int = 20
    ): Result<CursorPageBoard<PostReactionBoard>> = postRepository.getReactions(cursor, size)
}