package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.feed.component.PostSummaryCardSkeleton
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyPageSkeletonDimens {
    val blockRadius = 6.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val statSpacing = 12.dp
    val statPadding = 14.dp
    val statBlockWidth = 64.dp
    val webStatHeight = 60.dp
    val phoneStatHeight = 48.dp
    val webItemSpacing = 12.dp
    val phoneItemSpacing = 10.dp
    val webThanksColumnSpacing = 20.dp
    val phoneThanksColumnSpacing = 12.dp
    val thanksRowSpacing = 20.dp
    val titleBlockWidth = 96.dp
    val titleBlockHeight = 16.dp
    val titleMinHeight = 44.dp
    val linkItemHeight = 60.dp
}

private const val STAT_COUNT = 3
private const val SKELETON_CARD_COUNT = 3
private const val WEB_THANKS_COLUMN_COUNT = 3
private const val PHONE_THANKS_COLUMN_COUNT = 2
private const val WEB_THANKS_ROW_COUNT = 1
private const val PHONE_THANKS_ROW_COUNT = 2
private const val LINK_ITEM_COUNT = 2

@Composable
fun MyPageSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneSectionSpacing
    } else {
        MyPageSkeletonDimens.webSectionSpacing
    }
    val statHeight = if (isPhone) {
        MyPageSkeletonDimens.phoneStatHeight
    } else {
        MyPageSkeletonDimens.webStatHeight
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .neupShimmer(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        Column {
            HorizontalDivider(color = NeupTheme.colors.borderDefault)

            Row(
                modifier = Modifier.padding(vertical = MyPageSkeletonDimens.statPadding),
                horizontalArrangement = Arrangement.spacedBy(MyPageSkeletonDimens.statSpacing)
            ) {
                repeat(STAT_COUNT) {
                    Box(modifier = Modifier.weight(1f)) {
                        SkeletonBlock(
                            modifier = Modifier
                                .width(MyPageSkeletonDimens.statBlockWidth)
                                .height(statHeight)
                        )
                    }
                }
            }

            HorizontalDivider(color = NeupTheme.colors.borderDefault)
        }

        SkeletonThanksList(isPhone = isPhone)

        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        SkeletonPostList(isPhone = isPhone)

        Column {
            HorizontalDivider(color = NeupTheme.colors.borderDefault)

            repeat(LINK_ITEM_COUNT) {
                Spacer(modifier = Modifier.height(MyPageSkeletonDimens.linkItemHeight))
                HorizontalDivider(color = NeupTheme.colors.borderDefault)
            }
        }
    }
}

@Composable
private fun SkeletonThanksList(
    isPhone: Boolean,
    modifier: Modifier = Modifier
) {
    val columnCount = if (isPhone) PHONE_THANKS_COLUMN_COUNT else WEB_THANKS_COLUMN_COUNT
    val rowCount = if (isPhone) PHONE_THANKS_ROW_COUNT else WEB_THANKS_ROW_COUNT
    val headerSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneItemSpacing
    } else {
        MyPageSkeletonDimens.webItemSpacing
    }
    val columnSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneThanksColumnSpacing
    } else {
        MyPageSkeletonDimens.webThanksColumnSpacing
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(headerSpacing)
    ) {
        SkeletonTitle()

        Column(verticalArrangement = Arrangement.spacedBy(MyPageSkeletonDimens.thanksRowSpacing)) {
            repeat(rowCount) {
                Row(horizontalArrangement = Arrangement.spacedBy(columnSpacing)) {
                    repeat(columnCount) {
                        PostSummaryCardSkeleton(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonPostList(
    isPhone: Boolean,
    modifier: Modifier = Modifier
) {
    val itemSpacing = if (isPhone) {
        MyPageSkeletonDimens.phoneItemSpacing
    } else {
        MyPageSkeletonDimens.webItemSpacing
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        SkeletonTitle()

        if (isPhone) {
            repeat(SKELETON_CARD_COUNT) { MyPageCardSkeleton() }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(itemSpacing)) {
                repeat(SKELETON_CARD_COUNT) {
                    MyPageCardSkeleton(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SkeletonTitle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.heightIn(min = MyPageSkeletonDimens.titleMinHeight),
        contentAlignment = Alignment.Center
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(MyPageSkeletonDimens.titleBlockWidth)
                .height(MyPageSkeletonDimens.titleBlockHeight)
        )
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