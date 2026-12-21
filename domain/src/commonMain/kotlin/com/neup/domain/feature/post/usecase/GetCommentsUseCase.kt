package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetCommentsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<List<PostCommentBoard>> =
        postRepository.getComments(postId)
}