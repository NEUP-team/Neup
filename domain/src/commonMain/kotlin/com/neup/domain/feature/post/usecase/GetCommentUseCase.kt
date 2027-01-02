package com.neup.domain.feature.post.usecase

import com.neup.domain.common.exception.ApiErrorCode
import com.neup.domain.common.exception.recoverApiError
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetCommentUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long, commentId: Long): Result<PostCommentBoard?> =
        postRepository.getComment(postId = postId, commentId = commentId)
            .recoverApiError(ApiErrorCode.POST_NOT_FOUND, null)
            .recoverApiError(ApiErrorCode.COMMENT_NOT_FOUND, null)
}