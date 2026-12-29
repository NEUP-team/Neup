package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostWriteSkeletonDimens {
    val blockRadius = 6.dp
    val sectionSpacing = 24.dp
    val webColumnSpacing = 40.dp
    val subjectSpacing = 12.dp
    val subjectLineSpacing = 8.dp
    val webAvatarSize = 52.dp
    val phoneAvatarSize = 44.dp
    val authorBlockWidth = 80.dp
    val authorBlockHeight = 16.dp
    val fieldSpacing = 8.dp
    val webTitleBlockHeight = 40.dp
    val phoneTitleBlockHeight = 30.dp
    val labelBlockWidth = 96.dp
    val labelBlockHeight = 16.dp
    val fieldBlockHeight = 48.dp
    val reasonBlockHeight = 120.dp
    val previewWidth = 320.dp
    val previewBlockHeight = 200.dp
}

private const val TITLE_WIDTH_FRACTION = 0.6f

@Composable
fun PostWriteSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE

    if (isPhone) {
        SkeletonForm(modifier = modifier.neupShimmer())
    } else {
        Row(
            modifier = modifier.neupShimmer(),
            horizontalArrangement = Arrangement.spacedBy(PostWriteSkeletonDimens.webColumnSpacing)
        ) {
            SkeletonForm(modifier = Modifier.weight(1f))

            SkeletonBlock(
                modifier = Modifier
                    .width(PostWriteSkeletonDimens.previewWidth)
                    .height(PostWriteSkeletonDimens.previewBlockHeight)
            )
        }
    }
}

@Composable
private fun SkeletonForm(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val titleBlockHeight = if (isPhone) {
        PostWriteSkeletonDimens.phoneTitleBlockHeight
    } else {
        PostWriteSkeletonDimens.webTitleBlockHeight
    }
    val avatarSize = if (isPhone) {
        PostWriteSkeletonDimens.phoneAvatarSize
    } else {
        PostWriteSkeletonDimens.webAvatarSize
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostWriteSkeletonDimens.sectionSpacing)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(PostWriteSkeletonDimens.subjectSpacing)) {
            SkeletonBlock(
                modifier = Modifier.size(avatarSize),
                shape = CircleShape
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    PostWriteSkeletonDimens.subjectLineSpacing
                )
            ) {
                SkeletonBlock(
                    modifier = Modifier
                        .width(PostWriteSkeletonDimens.authorBlockWidth)
                        .height(PostWriteSkeletonDimens.authorBlockHeight)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(TITLE_WIDTH_FRACTION)
                        .height(titleBlockHeight)
                )
            }
        }

        SkeletonField(fieldHeight = PostWriteSkeletonDimens.fieldBlockHeight)
        SkeletonField(fieldHeight = PostWriteSkeletonDimens.reasonBlockHeight)
        SkeletonField(fieldHeight = PostWriteSkeletonDimens.fieldBlockHeight)
    }
}

@Composable
private fun SkeletonField(
    fieldHeight: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostWriteSkeletonDimens.fieldSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(PostWriteSkeletonDimens.labelBlockWidth)
                .height(PostWriteSkeletonDimens.labelBlockHeight)
        )
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
        )
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(PostWriteSkeletonDimens.blockRadius)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

@Preview(name = "웹사이트")
@Composable
private fun PostWriteSkeletonWebPreview() {
    NeupTheme {
        PostWriteSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostWriteSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostWriteSkeleton()
    }
}