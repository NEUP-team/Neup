package com.neup.presentation.ui.mypage.myreports.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
import com.neup.presentation.ui.mypage.myreports.model.MyReportReason
import com.neup.presentation.ui.mypage.myreports.model.MyReportStatus
import com.neup.presentation.ui.mypage.myreports.model.MyReportTarget
import com.neup.presentation.ui.mypage.myreports.model.MyReportUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.my_page_comment_time
import com.neup.resources.my_reports_comment
import com.neup.resources.my_reports_post
import com.neup.resources.my_reports_post_unavailable
import com.neup.resources.my_reports_status_kept
import com.neup.resources.my_reports_status_removed
import com.neup.resources.my_reports_status_waiting
import com.neup.resources.my_reports_subject_name
import com.neup.resources.post_detail_comment_unavailable
import com.neup.resources.post_detail_report_reason_abuse
import com.neup.resources.post_detail_report_reason_illegal
import com.neup.resources.post_detail_report_reason_other
import com.neup.resources.post_detail_report_reason_personal_info
import com.neup.resources.post_detail_report_reason_sexual
import com.neup.resources.post_detail_report_reason_spam
import com.neup.resources.post_detail_report_reason_subject_bashing
import com.neup.resources.reaction_reason
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private object MyReportItemDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val spacing = 4.dp
    val infoSpacing = 4.dp
    val statusSpacing = 12.dp
}

private const val SUBJECT_NAME_MAX_LINES = 1
private const val CONTENT_MAX_LINES = 2

@Composable
fun MyReportItem(
    report: MyReportUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeText = formatRelativeTime(report.createdAt)

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val padding = if (isPhone) MyReportItemDimens.phonePadding else MyReportItemDimens.webPadding
    val comment = report.target as? MyReportTarget.Comment
    val typeRes = if (comment == null) Res.string.my_reports_post else Res.string.my_reports_comment
    val contentText = when (val target = report.target) {
        is MyReportTarget.Post -> target.subjectName
        is MyReportTarget.Comment -> target.content
    }
    val unavailableRes = if (comment == null) {
        Res.string.my_reports_post_unavailable
    } else {
        Res.string.post_detail_comment_unavailable
    }
    val reasonRes = report.reason.labelRes()
    val statusRes = report.status.labelRes()
    val statusColor = if (report.status == MyReportStatus.REMOVED) {
        NeupBadgeColor.PRIMARY
    } else {
        NeupBadgeColor.NEUTRAL
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = report.isTargetVisible, onClick = onClick)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(MyReportItemDimens.spacing)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MyReportItemDimens.statusSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(MyReportItemDimens.infoSpacing)
            ) {
                Text(
                    text = stringResource(typeRes),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgRegular
                )
                comment?.subjectName?.let { subjectName ->
                    Text(
                        text = stringResource(Res.string.my_reports_subject_name, subjectName),
                        modifier = Modifier.weight(weight = 1f, fill = false),
                        color = NeupTheme.colors.textMuted,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = SUBJECT_NAME_MAX_LINES,
                        style = NeupTheme.typography.captionLgRegular
                    )
                }
                Text(
                    text = stringResource(Res.string.my_page_comment_time, timeText),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgRegular
                )
            }

            statusRes?.let { labelRes ->
                NeupBadge(text = stringResource(labelRes), color = statusColor)
            }
        }

        contentText?.let {
            Text(
                text = it,
                overflow = TextOverflow.Ellipsis,
                maxLines = CONTENT_MAX_LINES,
                style = NeupTheme.typography.bodyLgRegular
            )
        }
        if (!report.isTargetVisible) {
            Text(
                text = stringResource(unavailableRes),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodyLgRegular
            )
        }
        reasonRes?.let { labelRes ->
            Text(
                text = stringResource(Res.string.reaction_reason, stringResource(labelRes)),
                color = NeupTheme.colors.textSubtle,
                style = NeupTheme.typography.bodyMdRegular
            )
        }
    }
}

private fun MyReportReason.labelRes(): StringResource? = when (this) {
    MyReportReason.SUBJECT_BASHING -> Res.string.post_detail_report_reason_subject_bashing
    MyReportReason.ABUSE -> Res.string.post_detail_report_reason_abuse
    MyReportReason.SPAM -> Res.string.post_detail_report_reason_spam
    MyReportReason.SEXUAL -> Res.string.post_detail_report_reason_sexual
    MyReportReason.ILLEGAL -> Res.string.post_detail_report_reason_illegal
    MyReportReason.PERSONAL_INFO -> Res.string.post_detail_report_reason_personal_info
    MyReportReason.OTHER -> Res.string.post_detail_report_reason_other
    MyReportReason.UNKNOWN -> null
}

private fun MyReportStatus.labelRes(): StringResource? = when (this) {
    MyReportStatus.WAITING -> Res.string.my_reports_status_waiting
    MyReportStatus.REMOVED -> Res.string.my_reports_status_removed
    MyReportStatus.KEPT -> Res.string.my_reports_status_kept
    MyReportStatus.UNKNOWN -> null
}

@Preview(name = "웹사이트")
@Composable
private fun MyReportItemWebPreview() {
    NeupTheme {
        MyReportItem(
            report = DummyData.dummyMyReports.items.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyReportItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyReportItem(
            report = DummyData.dummyMyReports.items.first(),
            onClick = {}
        )
    }
}

@Preview(name = "볼 수 없는 글")
@Composable
private fun MyReportItemPostUnavailablePreview() {
    NeupTheme {
        MyReportItem(
            report = DummyData.dummyMyReports.items[1],
            onClick = {}
        )
    }
}

@Preview(name = "볼 수 없는 댓글")
@Composable
private fun MyReportItemCommentUnavailablePreview() {
    NeupTheme {
        MyReportItem(
            report = DummyData.dummyMyReports.items[2],
            onClick = {}
        )
    }
}