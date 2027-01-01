package com.neup.presentation.ui.mypage.mycomments.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyCommentsSkeletonDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val textHeight = 48.dp
    val textRadius = 6.dp
}

private const val SKELETON_ITEM_COUNT = 5

@Composable
fun MyCommentsSkeleton(modifier: Modifier = Modifier) {
    val padding = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        MyCommentsSkeletonDimens.phonePadding
    } else {
        MyCommentsSkeletonDimens.webPadding
    }

    Column(modifier = modifier.neupShimmer()) {
        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        repeat(SKELETON_ITEM_COUNT) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxWidth()
                    .height(MyCommentsSkeletonDimens.textHeight)
                    .clip(RoundedCornerShape(MyCommentsSkeletonDimens.textRadius))
                    .background(NeupTheme.colors.surfaceSubtle)
            )

            HorizontalDivider(color = NeupTheme.colors.borderDefault)
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyCommentsSkeletonWebPreview() {
    NeupTheme {
        MyCommentsSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyCommentsSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyCommentsSkeleton()
    }
}