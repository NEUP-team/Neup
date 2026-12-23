package com.neup.domain.feature.post.usecase

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetBookmarkedPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        cursor: String? = null,
        size: Int = 20
    ): Result<CursorPageBoard<PostBoard>> = postRepository.getBookmarkedPosts(cursor, size)
}