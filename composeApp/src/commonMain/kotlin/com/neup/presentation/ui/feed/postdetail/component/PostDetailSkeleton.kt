package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostDetailSkeletonDimens {
    val blockRadius = 6.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webBodySpacing = 40.dp
    val headerSpacing = 10.dp
    val lineSpacing = 10.dp
    val guideSpacing = 12.dp
    val categoryBlockWidth = 48.dp
    val categoryBlockHeight = 16.dp
    val webTitleBlockHeight = 40.dp
    val phoneTitleBlockHeight = 30.dp
    val authorBlockWidth = 120.dp
    val authorBlockHeight = 18.dp
    val labelBlockWidth = 96.dp
    val labelBlockHeight = 16.dp
    val lineHeight = 20.dp
    val guideBlockHeight = 72.dp
    val asideWidth = 300.dp
    val thanksBlockHeight = 120.dp
    val relatedPostSpacing = 12.dp
    val relatedPostBlockHeight = 104.dp
    val commentSpacing = 16.dp
    val commentInputBlockHeight = 72.dp
    val commentLineSpacing = 6.dp
}

private const val TITLE_WIDTH_FRACTION = 0.6f
private const val LAST_LINE_WIDTH_FRACTION = 0.5f
private const val GUIDE_COUNT = 3
private const val RELATED_POST_COUNT = 3
private const val COMMENT_COUNT = 2

@Composable
fun PostDetailSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = skeletonSectionSpacing(isPhone)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        SkeletonHeader()

        if (isPhone) {
            SkeletonMain()

            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PostDetailSkeletonDimens.thanksBlockHeight)
            )

            SkeletonRelatedPosts()

            SkeletonComments()
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    PostDetailSkeletonDimens.webBodySpacing
                )
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                ) {
                    SkeletonMain()

                    SkeletonRelatedPosts()

                    SkeletonComments()
                }

                SkeletonBlock(
                    modifier = Modifier
                        .width(PostDetailSkeletonDimens.asideWidth)
                        .height(PostDetailSkeletonDimens.thanksBlockHeight)
                )
            }
        }
    }
}

@Composable
private fun SkeletonHeader(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val titleBlockHeight = if (isPhone) {
        PostDetailSkeletonDimens.phoneTitleBlockHeight
    } else {
        PostDetailSkeletonDimens.webTitleBlockHeight
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.headerSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(PostDetailSkeletonDimens.categoryBlockWidth)
                .height(PostDetailSkeletonDimens.categoryBlockHeight)
        )
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth(TITLE_WIDTH_FRACTION)
                .height(titleBlockHeight)
        )
        SkeletonBlock(
            modifier = Modifier
                .width(PostDetailSkeletonDimens.authorBlockWidth)
                .height(PostDetailSkeletonDimens.authorBlockHeight)
        )
    }
}

@Composable
private fun SkeletonMain(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sectionSpacing = skeletonSectionSpacing(isPhone)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.lineSpacing)) {
            SkeletonBlock(
                modifier = Modifier
                    .width(PostDetailSkeletonDimens.labelBlockWidth)
                    .height(PostDetailSkeletonDimens.labelBlockHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PostDetailSkeletonDimens.lineHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PostDetailSkeletonDimens.lineHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(LAST_LINE_WIDTH_FRACTION)
                    .height(PostDetailSkeletonDimens.lineHeight)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.guideSpacing)
        ) {
            SkeletonBlock(
                modifier = Modifier
                    .width(PostDetailSkeletonDimens.labelBlockWidth)
                    .height(PostDetailSkeletonDimens.labelBlockHeight)
            )
            repeat(GUIDE_COUNT) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PostDetailSkeletonDimens.guideBlockHeight)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.lineSpacing)) {
            SkeletonBlock(
                modifier = Modifier
                    .width(PostDetailSkeletonDimens.labelBlockWidth)
                    .height(PostDetailSkeletonDimens.labelBlockHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(LAST_LINE_WIDTH_FRACTION)
                    .height(PostDetailSkeletonDimens.lineHeight)
            )
        }
    }
}

@Composable
private fun SkeletonRelatedPosts(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.relatedPostSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(PostDetailSkeletonDimens.labelBlockWidth)
                .height(PostDetailSkeletonDimens.labelBlockHeight)
        )

        if (isPhone) {
            repeat(RELATED_POST_COUNT) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PostDetailSkeletonDimens.relatedPostBlockHeight)
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    PostDetailSkeletonDimens.relatedPostSpacing
                )
            ) {
                repeat(RELATED_POST_COUNT) {
                    SkeletonBlock(
                        modifier = Modifier
                            .weight(1f)
                            .height(PostDetailSkeletonDimens.relatedPostBlockHeight)
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeletonComments(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.commentSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(PostDetailSkeletonDimens.labelBlockWidth)
                .height(PostDetailSkeletonDimens.labelBlockHeight)
        )
        SkeletonBlock(
            modifier = Modifier
                .fillMaxWidth()
                .height(PostDetailSkeletonDimens.commentInputBlockHeight)
        )

        repeat(COMMENT_COUNT) {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    PostDetailSkeletonDimens.commentLineSpacing
                )
            ) {
                SkeletonBlock(
                    modifier = Modifier
                        .width(PostDetailSkeletonDimens.authorBlockWidth)
                        .height(PostDetailSkeletonDimens.authorBlockHeight)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(PostDetailSkeletonDimens.lineHeight)
                )
            }
        }
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PostDetailSkeletonDimens.blockRadius))
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

private fun skeletonSectionSpacing(isPhone: Boolean) = if (isPhone) {
    PostDetailSkeletonDimens.phoneSectionSpacing
} else {
    PostDetailSkeletonDimens.webSectionSpacing
}

@Preview(name = "웹사이트")
@Composable
private fun PostDetailSkeletonWebPreview() {
    NeupTheme {
        PostDetailSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostDetailSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostDetailSkeleton()
    }
}