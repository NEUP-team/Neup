package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.repository.PostRepository

class CreateCommentUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long, content: String): Result<PostCommentBoard> =
        postRepository.createComment(postId, content)
}