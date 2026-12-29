package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostSummaryCardSkeletonDimens {
    val photoRadius = 14.dp
    val lineRadius = 6.dp
    val spacing = 8.dp
    val lineHeight = 16.dp
}

private const val PHOTO_ASPECT_RATIO = 4f / 3f
private const val AUTHOR_WIDTH_FRACTION = 0.4f
private const val SUBJECT_NAME_WIDTH_FRACTION = 0.7f

@Composable
fun PostSummaryCardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .neupShimmer(),
        verticalArrangement = Arrangement.spacedBy(PostSummaryCardSkeletonDimens.spacing)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PHOTO_ASPECT_RATIO)
                .clip(RoundedCornerShape(PostSummaryCardSkeletonDimens.photoRadius))
                .background(NeupTheme.colors.surfaceSubtle)
        )

        SkeletonLine(modifier = Modifier.fillMaxWidth(AUTHOR_WIDTH_FRACTION))
        SkeletonLine(modifier = Modifier.fillMaxWidth(SUBJECT_NAME_WIDTH_FRACTION))
        SkeletonLine(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SkeletonLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(PostSummaryCardSkeletonDimens.lineHeight)
            .clip(RoundedCornerShape(PostSummaryCardSkeletonDimens.lineRadius))
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

@Preview
@Composable
private fun PostSummaryCardSkeletonPreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostSummaryCardSkeleton()
    }
}