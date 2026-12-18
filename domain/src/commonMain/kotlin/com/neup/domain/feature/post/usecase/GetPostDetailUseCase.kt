package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetPostDetailUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<PostDetailBoard?> =
        postRepository.getPostDetail(postId)
}