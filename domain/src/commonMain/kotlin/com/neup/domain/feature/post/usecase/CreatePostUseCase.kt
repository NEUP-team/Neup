package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostWriteBoard
import com.neup.domain.feature.post.repository.PostRepository

class CreatePostUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(post: PostWriteBoard): Result<PostDetailBoard> =
        postRepository.createPost(post)
}