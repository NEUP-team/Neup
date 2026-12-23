package com.neup.domain.feature.post.usecase

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetCommentsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        postId: Long,
        cursor: String? = null,
        size: Int = 20
    ): Result<CursorPageBoard<PostCommentBoard>> = postRepository.getComments(postId, cursor, size)
}