package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostReportCreateBoard
import com.neup.domain.feature.post.repository.PostRepository

class ReportPostUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(postId: Long, report: PostReportCreateBoard): Result<Unit> =
        postRepository.reportPost(postId, report)
}