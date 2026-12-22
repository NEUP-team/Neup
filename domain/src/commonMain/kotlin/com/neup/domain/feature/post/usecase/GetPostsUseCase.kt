package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        category: String?,
        hook: String?,
        page: Int = 1,
        size: Int = 20
    ): Result<PostPageBoard> = postRepository.getPosts(
        category = category,
        hook = hook,
        page = page,
        size = size
    )
}