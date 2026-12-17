package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostCardSkeletonDimens {
    val webRadius = 18.dp
    val phoneRadius = 16.dp
    val borderWidth = 1.dp
    val webHeaderPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 18.dp)
    val phoneHeaderPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val webBodyPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 18.dp)
    val phoneBodyPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 14.dp)
    val blockRadius = 6.dp
    val headerSpacing = 8.dp
    val categoryBlockWidth = 40.dp
    val categoryBlockHeight = 14.dp
    val titleBlockHeight = 24.dp
    val reasonLineSpacing = 8.dp
    val reasonLineHeight = 16.dp
    val hookRowTopPadding = 12.dp
    val hookSpacing = 6.dp
    val hookBlockWidth = 64.dp
    val hookBlockHeight = 24.dp
    val footerTopPadding = 16.dp
    val footerBlockWidth = 96.dp
    val footerBlockHeight = 14.dp
}

private const val TITLE_WIDTH_FRACTION = 0.7f
private const val LAST_REASON_LINE_WIDTH_FRACTION = 0.6f

@Composable
fun PostCardSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) {
        PostCardSkeletonDimens.phoneRadius
    } else {
        PostCardSkeletonDimens.webRadius
    }
    val shape = RoundedCornerShape(radius)
    val headerPadding = if (isPhone) {
        PostCardSkeletonDimens.phoneHeaderPadding
    } else {
        PostCardSkeletonDimens.webHeaderPadding
    }
    val bodyPadding = if (isPhone) {
        PostCardSkeletonDimens.phoneBodyPadding
    } else {
        PostCardSkeletonDimens.webBodyPadding
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostCardSkeletonDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeupTheme.colors.surfaceSubtle)
                .padding(headerPadding),
            verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.headerSpacing)
        ) {
            SkeletonBlock(
                color = NeupTheme.colors.surfaceDefault,
                modifier = Modifier
                    .width(PostCardSkeletonDimens.categoryBlockWidth)
                    .height(PostCardSkeletonDimens.categoryBlockHeight)
            )
            SkeletonBlock(
                color = NeupTheme.colors.surfaceDefault,
                modifier = Modifier
                    .fillMaxWidth(TITLE_WIDTH_FRACTION)
                    .height(PostCardSkeletonDimens.titleBlockHeight)
            )
        }

        Column(modifier = Modifier.padding(bodyPadding)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.reasonLineSpacing)
            ) {
                SkeletonBlock(
                    color = NeupTheme.colors.surfaceSubtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PostCardSkeletonDimens.reasonLineHeight)
                )
                SkeletonBlock(
                    color = NeupTheme.colors.surfaceSubtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PostCardSkeletonDimens.reasonLineHeight)
                )
                SkeletonBlock(
                    color = NeupTheme.colors.surfaceSubtle,
                    modifier = Modifier
                        .fillMaxWidth(LAST_REASON_LINE_WIDTH_FRACTION)
                        .height(PostCardSkeletonDimens.reasonLineHeight)
                )
            }

            Row(
                modifier = Modifier.padding(top = PostCardSkeletonDimens.hookRowTopPadding),
                horizontalArrangement = Arrangement.spacedBy(PostCardSkeletonDimens.hookSpacing)
            ) {
                SkeletonBlock(
                    color = NeupTheme.colors.surfaceSubtle,
                    modifier = Modifier
                        .width(PostCardSkeletonDimens.hookBlockWidth)
                        .height(PostCardSkeletonDimens.hookBlockHeight)
                )
                SkeletonBlock(
                    color = NeupTheme.colors.surfaceSubtle,
                    modifier = Modifier
                        .width(PostCardSkeletonDimens.hookBlockWidth)
                        .height(PostCardSkeletonDimens.hookBlockHeight)
                )
            }

            SkeletonBlock(
                color = NeupTheme.colors.surfaceSubtle,
                modifier = Modifier
                    .padding(top = PostCardSkeletonDimens.footerTopPadding)
                    .width(PostCardSkeletonDimens.footerBlockWidth)
                    .height(PostCardSkeletonDimens.footerBlockHeight)
            )
        }
    }
}

@Composable
private fun SkeletonBlock(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PostCardSkeletonDimens.blockRadius))
            .background(color)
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