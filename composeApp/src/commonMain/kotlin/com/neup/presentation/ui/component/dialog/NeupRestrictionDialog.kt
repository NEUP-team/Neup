package com.neup.presentation.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.model.RestrictionNotice
import com.neup.presentation.model.RestrictionType
import com.neup.presentation.ui.component.NeupAppealGuide
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRemainingTime
import com.neup.resources.Res
import com.neup.resources.appeal_message
import com.neup.resources.reaction_comment_hidden
import com.neup.resources.reaction_comment_warned
import com.neup.resources.reaction_post_warned
import com.neup.resources.restriction_account_suspended_in_use_message
import com.neup.resources.restriction_account_suspended_message
import com.neup.resources.restriction_account_suspended_title
import com.neup.resources.restriction_appeal_label
import com.neup.resources.restriction_comment_daily_limit_message
import com.neup.resources.restriction_comment_hidden_message
import com.neup.resources.restriction_confirm
import com.neup.resources.restriction_content_not_allowed_appeal
import com.neup.resources.restriction_content_not_allowed_message
import com.neup.resources.restriction_content_not_allowed_title
import com.neup.resources.restriction_daily_limit_title
import com.neup.resources.restriction_period_ended
import com.neup.resources.restriction_period_endless
import com.neup.resources.restriction_period_label
import com.neup.resources.restriction_period_remaining
import com.neup.resources.restriction_post_daily_limit_message
import com.neup.resources.restriction_reason_label
import com.neup.resources.restriction_warned_message
import com.neup.resources.restriction_withdrawal
import com.neup.resources.restriction_withdrawal_label
import com.neup.resources.restriction_write_suspended_by_block_message
import com.neup.resources.restriction_write_suspended_message
import com.neup.resources.restriction_write_suspended_title
import com.neup.resources.restriction_write_suspension_ended_message
import com.neup.resources.restriction_write_suspension_ended_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

private object NeupRestrictionDialogDimens {
    val radius = 14.dp
    val topPadding = 8.dp
    val padding = 16.dp
    val rowSpacing = 12.dp
    val labelWidth = 64.dp
    val labelSpacing = 8.dp
}

@Composable
fun NeupRestrictionDialog(
    notice: RestrictionNotice,
    onContactCopyClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeupConfirmDialog(
        title = stringResource(notice.type.titleRes()),
        message = stringResource(notice.type.messageRes()),
        dismissText = null,
        confirmText = stringResource(Res.string.restriction_confirm),
        onDismiss = onDismiss,
        onConfirm = onDismiss,
        modifier = modifier
    ) {
        if (notice.type.isAppealable) {
            RestrictionDetail(
                notice = notice,
                onContactCopyClick = onContactCopyClick
            )
        }
    }
}

@Composable
private fun RestrictionDetail(
    notice: RestrictionNotice,
    onContactCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(NeupRestrictionDialogDimens.radius)
    val appealRes = if (notice.type == RestrictionType.CONTENT_NOT_ALLOWED) {
        Res.string.restriction_content_not_allowed_appeal
    } else {
        Res.string.appeal_message
    }
    val periodText = notice.periodText()

    Column(
        modifier = modifier
            .padding(top = NeupRestrictionDialogDimens.topPadding)
            .fillMaxWidth()
            .background(color = NeupTheme.colors.surfaceSubtle, shape = shape)
            .padding(NeupRestrictionDialogDimens.padding),
        verticalArrangement = Arrangement.spacedBy(NeupRestrictionDialogDimens.rowSpacing)
    ) {
        notice.violatedRule.labelRes()?.let { reasonRes ->
            RestrictionRow(label = stringResource(Res.string.restriction_reason_label)) {
                Text(
                    text = stringResource(reasonRes),
                    color = NeupTheme.colors.textDefault,
                    style = NeupTheme.typography.bodyMdRegular
                )
            }
        }

        periodText?.let {
            RestrictionRow(label = stringResource(Res.string.restriction_period_label)) {
                Text(
                    text = it,
                    color = NeupTheme.colors.textDefault,
                    style = NeupTheme.typography.bodyMdRegular
                )
            }
        }

        RestrictionRow(label = stringResource(Res.string.restriction_appeal_label)) {
            NeupAppealGuide(
                message = stringResource(appealRes),
                onCopyClick = onContactCopyClick
            )
        }

        if (notice.type.isAccountSuspended) {
            RestrictionRow(label = stringResource(Res.string.restriction_withdrawal_label)) {
                Text(
                    text = stringResource(Res.string.restriction_withdrawal),
                    color = NeupTheme.colors.textDefault,
                    style = NeupTheme.typography.bodyMdRegular
                )
            }
        }
    }
}

@Composable
private fun RestrictionRow(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(NeupRestrictionDialogDimens.labelSpacing)
    ) {
        Text(
            text = label,
            modifier = Modifier.width(NeupRestrictionDialogDimens.labelWidth),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodyMdRegular
        )
        content()
    }
}

@Composable
private fun RestrictionNotice.periodText(): String? = when (type) {
    RestrictionType.ACCOUNT_SUSPENDED,
    RestrictionType.ACCOUNT_SUSPENDED_IN_USE -> {
        stringResource(Res.string.restriction_period_endless)
    }

    RestrictionType.WRITE_SUSPENDED,
    RestrictionType.WRITE_SUSPENDED_BY_BLOCK -> writeSuspendedUntil?.let { suspendedUntil ->
        stringResource(Res.string.restriction_period_remaining, formatRemainingTime(suspendedUntil))
    }

    RestrictionType.WRITE_SUSPENSION_ENDED -> stringResource(Res.string.restriction_period_ended)

    RestrictionType.CONTENT_NOT_ALLOWED,
    RestrictionType.POST_DAILY_LIMIT,
    RestrictionType.COMMENT_DAILY_LIMIT,
    RestrictionType.POST_WARNED,
    RestrictionType.COMMENT_WARNED,
    RestrictionType.COMMENT_HIDDEN -> null
}

private fun RestrictionType.titleRes(): StringResource = when (this) {
    RestrictionType.ACCOUNT_SUSPENDED,
    RestrictionType.ACCOUNT_SUSPENDED_IN_USE -> Res.string.restriction_account_suspended_title

    RestrictionType.WRITE_SUSPENDED,
    RestrictionType.WRITE_SUSPENDED_BY_BLOCK -> Res.string.restriction_write_suspended_title

    RestrictionType.WRITE_SUSPENSION_ENDED -> Res.string.restriction_write_suspension_ended_title

    RestrictionType.CONTENT_NOT_ALLOWED -> Res.string.restriction_content_not_allowed_title

    RestrictionType.POST_DAILY_LIMIT,
    RestrictionType.COMMENT_DAILY_LIMIT -> Res.string.restriction_daily_limit_title

    RestrictionType.POST_WARNED -> Res.string.reaction_post_warned

    RestrictionType.COMMENT_WARNED -> Res.string.reaction_comment_warned

    RestrictionType.COMMENT_HIDDEN -> Res.string.reaction_comment_hidden
}

private fun RestrictionType.messageRes(): StringResource = when (this) {
    RestrictionType.ACCOUNT_SUSPENDED -> Res.string.restriction_account_suspended_message

    RestrictionType.ACCOUNT_SUSPENDED_IN_USE -> {
        Res.string.restriction_account_suspended_in_use_message
    }

    RestrictionType.WRITE_SUSPENDED -> Res.string.restriction_write_suspended_message

    RestrictionType.WRITE_SUSPENDED_BY_BLOCK -> {
        Res.string.restriction_write_suspended_by_block_message
    }

    RestrictionType.WRITE_SUSPENSION_ENDED -> {
        Res.string.restriction_write_suspension_ended_message
    }

    RestrictionType.CONTENT_NOT_ALLOWED -> Res.string.restriction_content_not_allowed_message

    RestrictionType.POST_DAILY_LIMIT -> Res.string.restriction_post_daily_limit_message

    RestrictionType.COMMENT_DAILY_LIMIT -> Res.string.restriction_comment_daily_limit_message

    RestrictionType.POST_WARNED,
    RestrictionType.COMMENT_WARNED -> Res.string.restriction_warned_message

    RestrictionType.COMMENT_HIDDEN -> Res.string.restriction_comment_hidden_message
}

@Preview(name = "이용 정지", showBackground = true, showSystemUi = true)
@Composable
private fun NeupRestrictionDialogAccountSuspendedPreview() {
    NeupTheme {
        NeupRestrictionDialog(
            notice = RestrictionNotice(
                type = RestrictionType.ACCOUNT_SUSPENDED,
                violatedRule = ViolatedRule.SPAM
            ),
            onContactCopyClick = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "쓰기 정지", showBackground = true, showSystemUi = true)
@Composable
private fun NeupRestrictionDialogWriteSuspendedPreview() {
    val writeSuspendedUntil = Clock.System.now() + 6.days

    NeupTheme {
        NeupRestrictionDialog(
            notice = RestrictionNotice(
                type = RestrictionType.WRITE_SUSPENDED,
                violatedRule = ViolatedRule.SPAM,
                writeSuspendedUntil = writeSuspendedUntil
            ),
            onContactCopyClick = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "하루 한도", showBackground = true, showSystemUi = true)
@Composable
private fun NeupRestrictionDialogDailyLimitPreview() {
    NeupTheme {
        NeupRestrictionDialog(
            notice = RestrictionNotice(RestrictionType.POST_DAILY_LIMIT),
            onContactCopyClick = {},
            onDismiss = {}
        )
    }
}