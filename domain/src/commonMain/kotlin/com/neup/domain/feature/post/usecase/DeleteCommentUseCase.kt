package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.repository.PostRepository

class DeleteCommentUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long, commentId: Long): Result<Unit> =
        postRepository.deleteComment(postId = postId, commentId = commentId)
}