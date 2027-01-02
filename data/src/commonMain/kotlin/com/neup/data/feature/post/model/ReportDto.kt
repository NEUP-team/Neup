package com.neup.data.feature.post.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyReportBoard
import com.neup.domain.feature.post.model.PostReportCreateBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class MyReportResponse(
    val id: Long,
    val targetType: String,
    val postId: Long,
    val commentId: Long?,
    val subjectName: String?,
    val content: String?,
    val reason: String,
    val detail: String?,
    val status: String,
    val isPostVisible: Boolean,
    val createdAt: String,
    val decidedAt: String?
)

@Serializable
internal data class MyReportListResponse(
    val items: List<MyReportResponse>,
    val nextCursor: String?
)

@Serializable
internal data class ReportCreateRequest(
    val reason: String,
    val detail: String?
)

internal fun MyReportResponse.toDomainModel(): MyReportBoard =
    MyReportBoard(
        id = id,
        targetType = targetType,
        postId = postId,
        commentId = commentId,
        subjectName = subjectName,
        content = content,
        reason = reason,
        detail = detail,
        status = status,
        isPostVisible = isPostVisible,
        createdAt = createdAt,
        decidedAt = decidedAt
    )

internal fun MyReportListResponse.toDomainModel(): CursorPageBoard<MyReportBoard> =
    CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = nextCursor
    )

internal fun PostReportCreateBoard.toDataModel(): ReportCreateRequest =
    ReportCreateRequest(reason = reason, detail = detail)