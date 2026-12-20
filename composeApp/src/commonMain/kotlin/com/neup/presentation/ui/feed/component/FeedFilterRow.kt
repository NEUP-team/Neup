package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupFilterChip
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object FeedFilterRowDimens {
    val webLabelWidth = 124.dp
    val webLabelSpacing = 14.dp
    val phoneLabelSpacing = 8.dp
    val webChipSpacing = 8.dp
    val phoneChipSpacing = 6.dp
}

@Composable
fun FeedFilterRow(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val chipSpacing = if (isPhone) {
        FeedFilterRowDimens.phoneChipSpacing
    } else {
        FeedFilterRowDimens.webChipSpacing
    }

    if (isPhone) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(FeedFilterRowDimens.phoneLabelSpacing)
        ) {
            Text(
                text = label,
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgExtraBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(chipSpacing),
                verticalArrangement = Arrangement.spacedBy(chipSpacing)
            ) {
                content()
            }
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(FeedFilterRowDimens.webLabelSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.width(FeedFilterRowDimens.webLabelWidth),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgExtraBold
            )

            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(chipSpacing),
                verticalArrangement = Arrangement.spacedBy(chipSpacing)
            ) {
                content()
            }
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun FeedFilterRowWebPreview() {
    NeupTheme {
        FeedFilterRow(label = "종류") {
            NeupFilterChip(
                label = "전체",
                selected = true,
                onClick = {}
            )
            NeupFilterChip(
                label = "아이돌",
                selected = false,
                onClick = {}
            )
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedFilterRowPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        FeedFilterRow(label = "종류") {
            NeupFilterChip(
                label = "전체",
                selected = true,
                onClick = {}
            )
            NeupFilterChip(
                label = "아이돌",
                selected = false,
                onClick = {}
            )
        }
    }
}