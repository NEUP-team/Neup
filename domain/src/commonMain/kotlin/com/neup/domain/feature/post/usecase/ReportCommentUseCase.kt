package com.neup.domain.feature.post.usecase

import com.neup.domain.feature.post.model.PostReportCreateBoard
import com.neup.domain.feature.post.repository.PostRepository

class ReportCommentUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        postId: Long,
        commentId: Long,
        report: PostReportCreateBoard
    ): Result<Unit> = postRepository.reportComment(
        postId = postId,
        commentId = commentId,
        report = report
    )
}