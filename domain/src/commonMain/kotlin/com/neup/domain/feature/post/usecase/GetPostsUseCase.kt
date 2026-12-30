package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetPostsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        category: String?,
        hooks: List<String>,
        keyword: String? = null,
        page: Int = 1,
        size: Int = 24
    ): Result<PostPageBoard> = postRepository.getPosts(
        category = category,
        hooks = hooks,
        keyword = keyword,
        page = page,
        size = size
    )
}