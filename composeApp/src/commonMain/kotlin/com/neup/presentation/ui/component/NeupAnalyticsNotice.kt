package com.neup.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.analytics_notice_items
import com.neup.resources.analytics_notice_items_label
import com.neup.resources.analytics_notice_optional
import com.neup.resources.analytics_notice_purpose
import com.neup.resources.analytics_notice_purpose_label
import com.neup.resources.analytics_notice_receiver
import com.neup.resources.analytics_notice_receiver_label
import org.jetbrains.compose.resources.stringResource

private object NeupAnalyticsNoticeDimens {
    val radius = 14.dp
    val padding = 14.dp
    val spacing = 6.dp
}

@Composable
fun NeupAnalyticsNotice(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(NeupAnalyticsNoticeDimens.radius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = NeupTheme.colors.surfaceSubtle, shape = shape)
            .padding(NeupAnalyticsNoticeDimens.padding),
        verticalArrangement = Arrangement.spacedBy(NeupAnalyticsNoticeDimens.spacing)
    ) {
        NoticeRow(
            label = stringResource(Res.string.analytics_notice_items_label),
            text = stringResource(Res.string.analytics_notice_items)
        )
        NoticeRow(
            label = stringResource(Res.string.analytics_notice_purpose_label),
            text = stringResource(Res.string.analytics_notice_purpose)
        )
        NoticeRow(
            label = stringResource(Res.string.analytics_notice_receiver_label),
            text = stringResource(Res.string.analytics_notice_receiver)
        )

        Text(
            text = stringResource(Res.string.analytics_notice_optional),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
    }
}

@Composable
private fun NoticeRow(
    label: String,
    text: String,
    modifier: Modifier = Modifier
) {
    val labelStyle = NeupTheme.typography.bodySmBold.toSpanStyle()
        .copy(color = NeupTheme.colors.textDefault)

    val noticeText = buildAnnotatedString {
        withStyle(labelStyle) { append(label) }
        append(" ")
        append(text)
    }

    Text(
        text = noticeText,
        modifier = modifier,
        color = NeupTheme.colors.textMuted,
        style = NeupTheme.typography.bodySmRegular
    )
}

@Preview
@Composable
private fun NeupAnalyticsNoticePreview() {
    NeupTheme {
        NeupAnalyticsNotice()
    }
}