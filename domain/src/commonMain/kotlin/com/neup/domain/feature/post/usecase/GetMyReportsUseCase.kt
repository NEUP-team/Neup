package com.neup.domain.feature.post.usecase

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyReportBoard
import com.neup.domain.feature.post.repository.PostRepository

class GetMyReportsUseCase(private val postRepository: PostRepository) {
    suspend operator fun invoke(
        cursor: String? = null,
        size: Int = 20
    ): Result<CursorPageBoard<MyReportBoard>> = postRepository.getMyReports(cursor, size)
}