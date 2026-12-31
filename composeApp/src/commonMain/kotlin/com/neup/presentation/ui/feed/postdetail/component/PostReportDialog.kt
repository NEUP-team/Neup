package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupFullScreenOverlay
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.feed.postdetail.model.PostReportReason
import com.neup.presentation.ui.theme.NeupLayoutType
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
import com.neup.resources.post_detail_report_reason_subject_bashing
import com.neup.resources.post_detail_report_reason_subject_bashing_description
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val DETAIL_MIN_LINES = 2
private const val DISMISS_BUTTON_WEIGHT = 1f
private const val CONFIRM_BUTTON_WEIGHT = 2f

private object PostReportDialogDimens {
    val maxWidth = 400.dp
    val radius = 18.dp
    val padding = 24.dp
    val sheetPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 26.dp)
    val spacing = 16.dp
    val textSpacing = 8.dp
    val reasonMinHeight = 46.dp
    val reasonPadding = 8.dp
    val reasonSpacing = 12.dp
    val reasonDescriptionStartPadding = 36.dp
    val buttonSpacing = 10.dp
}

@OptIn(ExperimentalMaterial3Api::class)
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
    when (NeupTheme.layoutType) {
        NeupLayoutType.PHONE -> {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                modifier = modifier,
                sheetState = rememberBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
                ),
                shape = RoundedCornerShape(
                    topStart = PostReportDialogDimens.radius,
                    topEnd = PostReportDialogDimens.radius
                ),
                containerColor = NeupTheme.colors.surfaceDefault,
                dragHandle = null
            ) {
                NeupFullScreenOverlay {
                    PostReportForm(
                        title = title,
                        selectedReason = selectedReason,
                        detailFieldState = detailFieldState,
                        isConfirmEnabled = isConfirmEnabled,
                        onReasonSelect = onReasonSelect,
                        onDismiss = onDismiss,
                        onConfirm = onConfirm,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(PostReportDialogDimens.sheetPadding)
                    )
                }
            }
        }

        NeupLayoutType.WEB -> {
            Dialog(onDismissRequest = onDismiss) {
                NeupFullScreenOverlay {
                    PostReportForm(
                        title = title,
                        selectedReason = selectedReason,
                        detailFieldState = detailFieldState,
                        isConfirmEnabled = isConfirmEnabled,
                        onReasonSelect = onReasonSelect,
                        onDismiss = onDismiss,
                        onConfirm = onConfirm,
                        modifier = modifier
                            .widthIn(max = PostReportDialogDimens.maxWidth)
                            .background(
                                color = NeupTheme.colors.surfaceDefault,
                                shape = RoundedCornerShape(PostReportDialogDimens.radius)
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(PostReportDialogDimens.padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun PostReportForm(
    title: String,
    selectedReason: PostReportReason?,
    detailFieldState: TextFieldState,
    isConfirmEnabled: Boolean,
    onReasonSelect: (PostReportReason) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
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
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodyMdRegular
            )
        }

        Column(modifier = Modifier.selectableGroup()) {
            PostReportReason.entries.forEach { reason ->
                PostReportReasonRow(
                    label = stringResource(reason.labelRes()),
                    description = reason.descriptionRes()?.let { stringResource(it) },
                    selected = reason == selectedReason,
                    onClick = { onReasonSelect(reason) }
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
                modifier = Modifier.weight(DISMISS_BUTTON_WEIGHT),
                color = NeupButtonColor.SUBTLE
            )
            NeupButton(
                text = stringResource(Res.string.post_detail_report_confirm),
                onClick = onConfirm,
                modifier = Modifier.weight(CONFIRM_BUTTON_WEIGHT),
                enabled = isConfirmEnabled
            )
        }
    }
}

@Composable
private fun PostReportReasonRow(
    label: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textStyle = if (selected) {
        NeupTheme.typography.bodyLgBold
    } else {
        NeupTheme.typography.bodyLgRegular
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            )
            .heightIn(min = PostReportDialogDimens.reasonMinHeight)
            .padding(vertical = PostReportDialogDimens.reasonPadding),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PostReportDialogDimens.reasonSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = NeupTheme.colors.primaryDefault,
                    unselectedColor = NeupTheme.colors.borderInput
                )
            )
            Text(
                text = label,
                color = NeupTheme.colors.textDefault,
                style = textStyle
            )
        }

        description?.let {
            Text(
                text = it,
                modifier = Modifier.padding(
                    start = PostReportDialogDimens.reasonDescriptionStartPadding
                ),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )
        }
    }
}

private fun PostReportReason.labelRes(): StringResource = when (this) {
    PostReportReason.SUBJECT_BASHING -> Res.string.post_detail_report_reason_subject_bashing
    PostReportReason.ABUSE -> Res.string.post_detail_report_reason_abuse
    PostReportReason.SPAM -> Res.string.post_detail_report_reason_spam
    PostReportReason.SEXUAL -> Res.string.post_detail_report_reason_sexual
    PostReportReason.ILLEGAL -> Res.string.post_detail_report_reason_illegal
    PostReportReason.PERSONAL_INFO -> Res.string.post_detail_report_reason_personal_info
    PostReportReason.OTHER -> Res.string.post_detail_report_reason_other
}

private fun PostReportReason.descriptionRes(): StringResource? =
    if (this == PostReportReason.SUBJECT_BASHING) {
        Res.string.post_detail_report_reason_subject_bashing_description
    } else {
        null
    }

@Preview(name = "휴대폰, 고르기 전", showBackground = true, showSystemUi = true)
@Composable
private fun PostReportDialogPhonePreview() {
    val detailFieldState = rememberTextFieldState()

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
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

@Preview(name = "웹사이트, 고름", showBackground = true, showSystemUi = true)
@Composable
private fun PostReportDialogWebPreview() {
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