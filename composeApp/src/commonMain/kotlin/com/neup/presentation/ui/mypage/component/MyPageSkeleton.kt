package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyPageSkeletonDimens {
    val blockRadius = 6.dp
    val webCardRadius = 16.dp
    val phoneCardRadius = 14.dp
    val borderWidth = 1.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webColumnSpacing = 32.dp
    val statSpacing = 12.dp
    val webStatHeight = 104.dp
    val phoneStatHeight = 76.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
    val titleBlockWidth = 96.dp
    val titleBlockHeight = 16.dp
    val webCardHeight = 110.dp
    val phoneCardHeight = 96.dp
}

private const val STAT_COUNT = 3
private const val SKELETON_CARD_COUNT = 2

@Composable
fun MyPageSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneSectionSpacing
    } else {
        MyPageSkeletonDimens.webSectionSpacing
    }
    val cardRadius = if (isPhone) {
        MyPageSkeletonDimens.phoneCardRadius
    } else {
        MyPageSkeletonDimens.webCardRadius
    }
    val statHeight = if (isPhone) {
        MyPageSkeletonDimens.phoneStatHeight
    } else {
        MyPageSkeletonDimens.webStatHeight
    }
    val itemSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneItemSpacing
    } else {
        MyPageSkeletonDimens.webItemSpacing
    }
    val cardHeight = if (isPhone) {
        MyPageSkeletonDimens.phoneCardHeight
    } else {
        MyPageSkeletonDimens.webCardHeight
    }
    val cardShape = RoundedCornerShape(cardRadius)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MyPageSkeletonDimens.statSpacing)) {
            repeat(STAT_COUNT) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(statHeight)
                        .border(
                            width = MyPageSkeletonDimens.borderWidth,
                            color = NeupTheme.colors.borderDefault,
                            shape = cardShape
                        )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(MyPageSkeletonDimens.webColumnSpacing)) {
            SkeletonListColumn(
                cardShape = cardShape,
                cardHeight = cardHeight,
                itemSpacing = itemSpacing,
                modifier = Modifier.weight(1f)
            )

            if (!isPhone) {
                SkeletonListColumn(
                    cardShape = cardShape,
                    cardHeight = cardHeight,
                    itemSpacing = itemSpacing,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SkeletonListColumn(
    cardShape: Shape,
    cardHeight: Dp,
    itemSpacing: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(MyPageSkeletonDimens.titleBlockWidth)
                .height(MyPageSkeletonDimens.titleBlockHeight)
        )
        repeat(SKELETON_CARD_COUNT) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight)
                    .clip(cardShape)
                    .background(NeupTheme.colors.surfaceSubtle)
            )
        }
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(MyPageSkeletonDimens.blockRadius))
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageSkeletonWebPreview() {
    NeupTheme {
        MyPageSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageSkeleton()
    }
}