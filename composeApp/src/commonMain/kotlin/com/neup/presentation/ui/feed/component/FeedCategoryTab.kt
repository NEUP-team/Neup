package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object FeedCategoryTabDimens {
    val minHeight = 44.dp
}

@Composable
fun FeedCategoryTab(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val labelColor = if (selected) NeupTheme.colors.textDefault else NeupTheme.colors.textMuted
    val labelStyle = if (selected) {
        NeupTheme.typography.bodyMdBold
    } else {
        NeupTheme.typography.bodyMdRegular
    }

    Box(
        modifier = modifier
            .heightIn(min = FeedCategoryTabDimens.minHeight)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = labelColor,
            style = labelStyle
        )
    }
}

@Preview
@Composable
private fun FeedCategoryTabPreview() {
    NeupTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            FeedCategoryTab(
                selected = true,
                onClick = {},
                label = "전체"
            )
            FeedCategoryTab(
                selected = false,
                onClick = {},
                label = "아이돌"
            )
        }
    }
}