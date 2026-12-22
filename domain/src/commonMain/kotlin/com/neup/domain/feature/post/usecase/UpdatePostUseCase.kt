package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostWriteBoard
import com.neup.domain.feature.post.repository.PostRepository

class UpdatePostUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long, post: PostWriteBoard): Result<PostDetailBoard> =
        postRepository.updatePost(postId, post)
}