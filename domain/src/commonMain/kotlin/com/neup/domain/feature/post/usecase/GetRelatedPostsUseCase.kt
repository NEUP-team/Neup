package com.neup.domain.feature.post.usecase

import com.neup.domain.common.exception.ApiErrorCode
import com.neup.domain.common.exception.recoverApiError
import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetRelatedPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        postId: Long,
        cursor: String? = null,
        size: Int = 24
    ): Result<CursorPageBoard<PostBoard>?> =
        postRepository.getRelatedPosts(postId, cursor, size)
            .recoverApiError(ApiErrorCode.POST_NOT_FOUND, null)
}