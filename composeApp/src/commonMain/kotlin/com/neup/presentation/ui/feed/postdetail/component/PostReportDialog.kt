package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.component.NeupFilterChipType
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.PostReportReason
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_detail_report_confirm
import com.neup.resources.post_detail_report_detail_placeholder
import com.neup.resources.post_detail_report_dismiss
import com.neup.resources.post_detail_report_message
import com.neup.resources.post_detail_report_reason_abuse
import com.neup.resources.post_detail_report_reason_illegal
import com.neup.resources.post_detail_report_reason_other
import com.neup.resources.post_detail_report_reason_personal_info
import com.neup.resources.post_detail_report_reason_sexual
import com.neup.resources.post_detail_report_reason_spam
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val DETAIL_MIN_LINES = 2

private object PostReportDialogDimens {
    val maxWidth = 400.dp
    val radius = 16.dp
    val padding = 24.dp
    val spacing = 16.dp
    val textSpacing = 8.dp
    val chipSpacing = 8.dp
    val buttonSpacing = 8.dp
}

@Composable
fun PostReportDialog(
    title: String,
    selectedReason: PostReportReason?,
    detailFieldState: TextFieldState,
    isConfirmEnabled: Boolean,
    onReasonSelect: (PostReportReason) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(PostReportDialogDimens.radius)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .widthIn(max = PostReportDialogDimens.maxWidth)
                .background(color = NeupTheme.colors.surfaceDefault, shape = shape)
                .verticalScroll(rememberScrollState())
                .padding(PostReportDialogDimens.padding),
            verticalArrangement = Arrangement.spacedBy(PostReportDialogDimens.spacing)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(PostReportDialogDimens.textSpacing)
            ) {
                Text(
                    text = title,
                    color = NeupTheme.colors.textDefault,
                    style = NeupTheme.typography.headingSmExtraBold
                )
                Text(
                    text = stringResource(Res.string.post_detail_report_message),
                    color = NeupTheme.colors.textSubtle,
                    style = NeupTheme.typography.bodyMdRegular
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(PostReportDialogDimens.chipSpacing),
                verticalArrangement = Arrangement.spacedBy(PostReportDialogDimens.chipSpacing)
            ) {
                PostReportReason.entries.forEach { reason ->
                    NeupFilterChip(
                        label = stringResource(reason.labelRes()),
                        selected = reason == selectedReason,
                        onClick = { onReasonSelect(reason) },
                        type = NeupFilterChipType.HOOK
                    )
                }
            }

            NeupTextField(
                state = detailFieldState,
                placeholder = stringResource(Res.string.post_detail_report_detail_placeholder),
                modifier = Modifier.fillMaxWidth(),
                maxLength = PostDetailUiState.REPORT_DETAIL_MAX_LENGTH,
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = DETAIL_MIN_LINES)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(PostReportDialogDimens.buttonSpacing)
            ) {
                NeupButton(
                    text = stringResource(Res.string.post_detail_report_dismiss),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    color = NeupButtonColor.SECONDARY
                )
                NeupButton(
                    text = stringResource(Res.string.post_detail_report_confirm),
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    enabled = isConfirmEnabled
                )
            }
        }
    }
}

private fun PostReportReason.labelRes(): StringResource = when (this) {
    PostReportReason.SPAM -> Res.string.post_detail_report_reason_spam
    PostReportReason.ABUSE -> Res.string.post_detail_report_reason_abuse
    PostReportReason.SEXUAL -> Res.string.post_detail_report_reason_sexual
    PostReportReason.ILLEGAL -> Res.string.post_detail_report_reason_illegal
    PostReportReason.PERSONAL_INFO -> Res.string.post_detail_report_reason_personal_info
    PostReportReason.OTHER -> Res.string.post_detail_report_reason_other
}

@Preview(name = "고르기 전", showBackground = true, showSystemUi = true)
@Composable
private fun PostReportDialogEmptyPreview() {
    val detailFieldState = rememberTextFieldState()

    NeupTheme {
        PostReportDialog(
            title = "이 소개를 신고할까요?",
            selectedReason = null,
            detailFieldState = detailFieldState,
            isConfirmEnabled = false,
            onReasonSelect = {},
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "고름", showBackground = true, showSystemUi = true)
@Composable
private fun PostReportDialogSelectedPreview() {
    val detailFieldState = rememberTextFieldState("같은 광고를 여러 번 올렸어요")

    NeupTheme {
        PostReportDialog(
            title = "이 댓글을 신고할까요?",
            selectedReason = PostReportReason.SPAM,
            detailFieldState = detailFieldState,
            isConfirmEnabled = true,
            onReasonSelect = {},
            onDismiss = {},
            onConfirm = {}
        )
    }
}