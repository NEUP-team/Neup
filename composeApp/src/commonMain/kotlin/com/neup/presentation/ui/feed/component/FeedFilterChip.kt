package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object FeedFilterChipDimens {
    val minHeight = 44.dp
    val radius = 22.dp
    val borderWidth = 1.dp
    val webCategoryPadding = PaddingValues(horizontal = 18.dp)
    val phoneCategoryPadding = PaddingValues(horizontal = 13.dp)
    val hookPadding = PaddingValues(horizontal = 14.dp)
    val previewSpacing = 8.dp
}

enum class FeedFilterChipType {
    CATEGORY,
    HOOK
}

@Composable
fun FeedFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: FeedFilterChipType = FeedFilterChipType.CATEGORY
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(FeedFilterChipDimens.radius)
    val containerColor = if (selected) {
        NeupTheme.colors.surfaceInverse
    } else {
        NeupTheme.colors.surfaceDefault
    }
    val contentColor = if (selected) NeupTheme.colors.textInverse else NeupTheme.colors.textDefault
    val borderColor = if (selected) {
        NeupTheme.colors.surfaceInverse
    } else {
        NeupTheme.colors.borderStrong
    }
    val padding = when (type) {
        FeedFilterChipType.CATEGORY -> {
            if (isPhone) {
                FeedFilterChipDimens.phoneCategoryPadding
            } else {
                FeedFilterChipDimens.webCategoryPadding
            }
        }

        FeedFilterChipType.HOOK -> FeedFilterChipDimens.hookPadding
    }
    val style = when (type) {
        FeedFilterChipType.CATEGORY -> {
            if (isPhone) NeupTheme.typography.bodySmBold else NeupTheme.typography.bodyMdBold
        }

        FeedFilterChipType.HOOK -> NeupTheme.typography.bodySmMedium
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = FeedFilterChipDimens.minHeight)
            .clip(shape)
            .background(containerColor)
            .border(width = FeedFilterChipDimens.borderWidth, color = borderColor, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            style = style
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun FeedFilterChipWebPreview() {
    NeupTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(FeedFilterChipDimens.previewSpacing)) {
            FeedFilterChip(
                label = "전체",
                selected = true,
                onClick = {}
            )
            FeedFilterChip(
                label = "아이돌",
                selected = false,
                onClick = {}
            )
            FeedFilterChip(
                label = "성장 서사",
                selected = true,
                onClick = {},
                type = FeedFilterChipType.HOOK
            )
            FeedFilterChip(
                label = "반전 매력",
                selected = false,
                onClick = {},
                type = FeedFilterChipType.HOOK
            )
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedFilterChipPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        Row(horizontalArrangement = Arrangement.spacedBy(FeedFilterChipDimens.previewSpacing)) {
            FeedFilterChip(
                label = "전체",
                selected = true,
                onClick = {}
            )
            FeedFilterChip(
                label = "아이돌",
                selected = false,
                onClick = {}
            )
        }
    }
}