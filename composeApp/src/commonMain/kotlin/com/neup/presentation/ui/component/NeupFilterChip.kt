package com.neup.presentation.ui.component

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

private object NeupFilterChipDimens {
    val minHeight = 44.dp
    val radius = 22.dp
    val borderWidth = 1.dp
    val webCategoryPadding = PaddingValues(horizontal = 18.dp)
    val phoneCategoryPadding = PaddingValues(horizontal = 13.dp)
    val hookPadding = PaddingValues(horizontal = 14.dp)
}

enum class NeupFilterChipType {
    CATEGORY,
    HOOK
}

@Composable
fun NeupFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: NeupFilterChipType = NeupFilterChipType.CATEGORY
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(NeupFilterChipDimens.radius)
    val containerColor = if (selected) {
        NeupTheme.colors.surfaceSelected
    } else {
        NeupTheme.colors.surfaceDefault
    }
    val contentColor = if (selected) {
        NeupTheme.colors.primaryDefault
    } else {
        NeupTheme.colors.textDefault
    }
    val borderColor = if (selected) {
        NeupTheme.colors.primaryDefault
    } else {
        NeupTheme.colors.borderStrong
    }
    val padding = when (type) {
        NeupFilterChipType.CATEGORY -> {
            if (isPhone) {
                NeupFilterChipDimens.phoneCategoryPadding
            } else {
                NeupFilterChipDimens.webCategoryPadding
            }
        }

        NeupFilterChipType.HOOK -> NeupFilterChipDimens.hookPadding
    }
    val style = when (type) {
        NeupFilterChipType.CATEGORY -> {
            if (isPhone) NeupTheme.typography.bodySmBold else NeupTheme.typography.bodyMdBold
        }

        NeupFilterChipType.HOOK -> NeupTheme.typography.bodySmMedium
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = NeupFilterChipDimens.minHeight)
            .clip(shape)
            .background(containerColor)
            .border(width = NeupFilterChipDimens.borderWidth, color = borderColor, shape = shape)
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
private fun NeupFilterChipWebPreview() {
    NeupTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            NeupFilterChip(
                label = "성장 서사",
                selected = true,
                onClick = {},
                type = NeupFilterChipType.HOOK
            )
            NeupFilterChip(
                label = "반전 매력",
                selected = false,
                onClick = {},
                type = NeupFilterChipType.HOOK
            )
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupFilterChipPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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