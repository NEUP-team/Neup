package com.neup.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object NeupBadgeDimens {
    val radius = 10.dp
    val padding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
}

enum class NeupBadgeColor {
    PRIMARY,
    NEUTRAL
}

@Composable
fun NeupBadge(
    text: String,
    color: NeupBadgeColor,
    modifier: Modifier = Modifier
) {
    val containerColor = when (color) {
        NeupBadgeColor.PRIMARY -> NeupTheme.colors.primarySubtle
        NeupBadgeColor.NEUTRAL -> NeupTheme.colors.surfaceSubtle
    }
    val contentColor = when (color) {
        NeupBadgeColor.PRIMARY -> NeupTheme.colors.primaryStrong
        NeupBadgeColor.NEUTRAL -> NeupTheme.colors.textSubtle
    }

    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(NeupBadgeDimens.radius))
            .background(containerColor)
            .padding(NeupBadgeDimens.padding),
        color = contentColor,
        style = NeupTheme.typography.captionMdBold
    )
}

@Preview(name = "강조")
@Composable
private fun NeupBadgePrimaryPreview() {
    NeupTheme {
        NeupBadge(
            text = "덕분에 빠졌어요",
            color = NeupBadgeColor.PRIMARY
        )
    }
}

@Preview(name = "기본")
@Composable
private fun NeupBadgeNeutralPreview() {
    NeupTheme {
        NeupBadge(
            text = "소개한 사람",
            color = NeupBadgeColor.NEUTRAL
        )
    }
}