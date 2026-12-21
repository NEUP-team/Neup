package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import com.neup.domain.feature.post.repository.PostRepository

class CreateCommentUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        postId: Long,
        comment: PostCommentCreateBoard
    ): Result<PostCommentBoard> = postRepository.createComment(postId, comment)
}