package com.neup.presentation.ui.reaction.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object ReactionSkeletonDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val spacing = 12.dp
    val webAvatarSize = 52.dp
    val phoneAvatarSize = 44.dp
    val textHeight = 68.dp
    val textRadius = 6.dp
}

private const val SKELETON_ITEM_COUNT = 5

@Composable
fun ReactionSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val padding = if (isPhone) {
        ReactionSkeletonDimens.phonePadding
    } else {
        ReactionSkeletonDimens.webPadding
    }
    val avatarSize = if (isPhone) {
        ReactionSkeletonDimens.phoneAvatarSize
    } else {
        ReactionSkeletonDimens.webAvatarSize
    }

    Column(modifier = modifier.neupShimmer()) {
        repeat(SKELETON_ITEM_COUNT) {
            Row(
                modifier = Modifier.padding(padding),
                horizontalArrangement = Arrangement.spacedBy(ReactionSkeletonDimens.spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape)
                        .background(NeupTheme.colors.surfaceSubtle)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(ReactionSkeletonDimens.textHeight)
                        .clip(RoundedCornerShape(ReactionSkeletonDimens.textRadius))
                        .background(NeupTheme.colors.surfaceSubtle)
                )
            }

            HorizontalDivider(color = NeupTheme.colors.borderDefault)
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