package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostCardSkeletonDimens {
    val dividerThickness = 1.dp
    val webTopPadding = 36.dp
    val phoneTopPadding = 26.dp
    val webColumnSpacing = 52.dp
    val itemSpacing = 14.dp
    val webAvatarSize = 52.dp
    val phoneAvatarSize = 44.dp
    val authorSpacing = 12.dp
    val lineSpacing = 8.dp
    val blockRadius = 6.dp
    val authorBlockWidth = 80.dp
    val titleBlockWidth = 160.dp
    val titleBlockHeight = 24.dp
    val leadLineHeight = 26.dp
    val lineHeight = 16.dp
}

private const val LEAD_COLUMN_WEIGHT = 5f
private const val BODY_COLUMN_WEIGHT = 4f
private const val LAST_LINE_WIDTH_FRACTION = 0.6f

@Composable
fun PostCardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .neupShimmer()
    ) {
        HorizontalDivider(
            thickness = PostCardSkeletonDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )

        if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
            Column(
                modifier = Modifier.padding(top = PostCardSkeletonDimens.phoneTopPadding),
                verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.itemSpacing)
            ) {
                SkeletonTitle()

                SkeletonLines(lineHeight = PostCardSkeletonDimens.leadLineHeight)

                SkeletonLines(lineHeight = PostCardSkeletonDimens.lineHeight)
            }
        } else {
            Row(
                modifier = Modifier.padding(top = PostCardSkeletonDimens.webTopPadding),
                horizontalArrangement = Arrangement.spacedBy(
                    PostCardSkeletonDimens.webColumnSpacing
                )
            ) {
                SkeletonLines(
                    lineHeight = PostCardSkeletonDimens.leadLineHeight,
                    modifier = Modifier.weight(LEAD_COLUMN_WEIGHT)
                )

                Column(
                    modifier = Modifier.weight(BODY_COLUMN_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.itemSpacing)
                ) {
                    SkeletonTitle()

                    SkeletonLines(lineHeight = PostCardSkeletonDimens.lineHeight)
                }
            }
        }
    }
}

@Composable
private fun SkeletonTitle(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val avatarSize = if (isPhone) {
        PostCardSkeletonDimens.phoneAvatarSize
    } else {
        PostCardSkeletonDimens.webAvatarSize
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.authorSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeletonBlock(
            modifier = Modifier.size(avatarSize),
            shape = CircleShape
        )

        Column(verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.lineSpacing)) {
            SkeletonBlock(
                modifier = Modifier
                    .width(PostCardSkeletonDimens.authorBlockWidth)
                    .height(PostCardSkeletonDimens.lineHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .width(PostCardSkeletonDimens.titleBlockWidth)
                    .height(PostCardSkeletonDimens.titleBlockHeight)
            )
        }
    }
}

@Composable
private fun SkeletonLines(
    lineHeight: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.lineSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth()
                .height(lineHeight)
        )
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth(LAST_LINE_WIDTH_FRACTION)
                .height(lineHeight)
        )
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(PostCardSkeletonDimens.blockRadius)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

@Preview(name = "웹사이트")
@Composable
private fun PostCardSkeletonWebPreview() {
    NeupTheme {
        PostCardSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostCardSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostCardSkeleton()
    }
}