package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetBookmarkedPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<List<PostBoard>> = postRepository.getBookmarkedPosts()
}