package com.neup.presentation.ui.reaction.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object ReactionSkeletonDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val webColumnSpacing = 32.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
    val webItemHeight = 56.dp
    val phoneItemHeight = 50.dp
}

private const val SKELETON_ITEM_COUNT = 3

@Composable
fun ReactionSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) {
        ReactionSkeletonDimens.phoneRadius
    } else {
        ReactionSkeletonDimens.webRadius
    }
    val itemSpacing = if (isPhone) {
        ReactionSkeletonDimens.phoneItemSpacing
    } else {
        ReactionSkeletonDimens.webItemSpacing
    }
    val itemHeight = if (isPhone) {
        ReactionSkeletonDimens.phoneItemHeight
    } else {
        ReactionSkeletonDimens.webItemHeight
    }
    val shape = RoundedCornerShape(radius)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ReactionSkeletonDimens.webColumnSpacing)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            repeat(SKELETON_ITEM_COUNT) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clip(shape)
                        .background(NeupTheme.colors.surfaceSubtle)
                )
            }
        }

        if (!isPhone) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun ReactionSkeletonWebPreview() {
    NeupTheme {
        ReactionSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun ReactionSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        ReactionSkeleton()
    }
}