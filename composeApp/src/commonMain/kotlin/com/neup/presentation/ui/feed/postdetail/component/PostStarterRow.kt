package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.model.PostStarterUiModel
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import org.jetbrains.compose.resources.stringResource

private object PostStarterRowDimens {
    val radius = 14.dp
    val borderWidth = 1.dp
    val webPadding = 18.dp
    val phonePadding = 14.dp
    val webSpacing = 16.dp
    val phoneSpacing = 12.dp
    val orderSize = 34.dp
    val textSpacing = 2.dp
}

@Composable
fun PostStarterRow(
    starter: PostStarterUiModel,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(PostStarterRowDimens.radius)
    val padding = if (isPhone) {
        PostStarterRowDimens.phonePadding
    } else {
        PostStarterRowDimens.webPadding
    }
    val spacing = if (isPhone) {
        PostStarterRowDimens.phoneSpacing
    } else {
        PostStarterRowDimens.webSpacing
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyMdRegular
    } else {
        NeupTheme.typography.bodyLgRegular
    }
    val kindLabelRes = starter.kind.labelRes()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostStarterRowDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(PostStarterRowDimens.orderSize)
                .clip(CircleShape)
                .background(NeupTheme.colors.surfaceInverse),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = starter.order.toString(),
                color = NeupTheme.colors.textInverse,
                style = NeupTheme.typography.bodyMdExtraBold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PostStarterRowDimens.textSpacing)
        ) {
            kindLabelRes?.let {
                Text(
                    text = stringResource(it),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgExtraBold
                )
            }
            Text(
                text = starter.title,
                style = titleStyle
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostStarterRowWebPreview() {
    NeupTheme {
        PostStarterRow(starter = DummyData.dummyPostDetail.starters.first())
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostStarterRowPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostStarterRow(starter = DummyData.dummyPostDetail.starters.first())
    }
}