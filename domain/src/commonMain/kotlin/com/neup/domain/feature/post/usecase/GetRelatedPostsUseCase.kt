package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetRelatedPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<List<PostBoard>?> =
        postRepository.getRelatedPosts(postId)
}