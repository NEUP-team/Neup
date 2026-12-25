package com.neup.data.feature.post.model

import com.neup.domain.feature.post.model.PostReportCreateBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class ReportCreateRequest(
    val reason: String,
    val detail: String?
)

internal fun PostReportCreateBoard.toDataModel(): ReportCreateRequest =
    ReportCreateRequest(reason = reason, detail = detail)