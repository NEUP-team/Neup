package com.neup.presentation.ui.mypage.myreports.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyReportBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import kotlin.time.Instant

data class MyReportUiModel(
    val id: Long,
    val postId: Long,
    val target: MyReportTarget,
    val reason: MyReportReason,
    val status: MyReportStatus,
    val isTargetVisible: Boolean,
    val createdAt: Instant
)

fun MyReportBoard.toUiModel(): MyReportUiModel? {
    val target = when (MyReportTargetType.from(targetType)) {
        MyReportTargetType.POST -> MyReportTarget.Post(subjectName)

        MyReportTargetType.COMMENT -> {
            MyReportTarget.Comment(
                commentId = commentId ?: return null,
                subjectName = subjectName,
                content = content
            )
        }

        MyReportTargetType.UNKNOWN -> return null
    }
    val isTargetVisible = when (target) {
        is MyReportTarget.Post -> isPostVisible
        is MyReportTarget.Comment -> isPostVisible && target.content != null
    }

    return MyReportUiModel(
        id = id,
        postId = postId,
        target = target,
        reason = MyReportReason.from(reason),
        status = MyReportStatus.from(status),
        isTargetVisible = isTargetVisible,
        createdAt = Instant.parse(createdAt)
    )
}

fun CursorPageBoard<MyReportBoard>.toUiModel(): CursorPageUiModel<MyReportUiModel> =
    CursorPageUiModel(
        items = items.mapNotNull { it.toUiModel() },
        nextCursor = nextCursor
    )