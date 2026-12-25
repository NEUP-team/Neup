package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostBookmarkBoard
import com.neup.domain.feature.post.repository.PostRepository

class RemoveBookmarkUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long): Result<PostBookmarkBoard> =
        postRepository.removeBookmark(postId)
}