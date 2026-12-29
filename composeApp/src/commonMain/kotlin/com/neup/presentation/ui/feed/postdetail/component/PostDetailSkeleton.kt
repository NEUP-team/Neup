package com.neup.presentation.ui.feed.postdetail.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.neupShimmer
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostDetailSkeletonDimens {
    val blockRadius = 6.dp
    val webSectionSpacing = 32.dp
    val phoneSectionSpacing = 24.dp
    val webBodySpacing = 52.dp
    val titleRowSpacing = 12.dp
    val webAvatarSize = 52.dp
    val phoneAvatarSize = 44.dp
    val commentAvatarSize = 36.dp
    val lineSpacing = 10.dp
    val guideSpacing = 12.dp
    val titleBlockHeight = 30.dp
    val authorBlockWidth = 120.dp
    val authorBlockHeight = 18.dp
    val labelBlockWidth = 96.dp
    val labelBlockHeight = 22.dp
    val leadBlockHeight = 72.dp
    val lineHeight = 20.dp
    val guideBlockHeight = 52.dp
    val thanksBlockHeight = 48.dp
    val relatedPostSpacing = 12.dp
    val relatedPostBlockHeight = 104.dp
    val commentSpacing = 16.dp
    val commentInputBlockHeight = 72.dp
    val commentLineSpacing = 6.dp
}

private const val INTRO_COLUMN_WEIGHT = 2f
private const val RELATED_COLUMN_WEIGHT = 1f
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
        modifier = modifier
            .fillMaxWidth()
            .neupShimmer(),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        if (isPhone) {
            SkeletonHeader()

            SkeletonLead()

            SkeletonReason()

            SkeletonGuides()

            SkeletonThanks()

            SkeletonRelatedPosts()

            SkeletonComments()
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    PostDetailSkeletonDimens.webBodySpacing
                )
            ) {
                Column(
                    modifier = Modifier.weight(INTRO_COLUMN_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                ) {
                    SkeletonHeader()

                    SkeletonLead()

                    SkeletonReason()

                    SkeletonThanks()

                    SkeletonGuides()

                    SkeletonComments()
                }

                SkeletonRelatedPosts(modifier = Modifier.weight(RELATED_COLUMN_WEIGHT))
            }
        }
    }
}

@Composable
private fun SkeletonHeader(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val avatarSize = if (isPhone) {
        PostDetailSkeletonDimens.phoneAvatarSize
    } else {
        PostDetailSkeletonDimens.webAvatarSize
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.titleRowSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SkeletonBlock(
            modifier = Modifier.size(avatarSize),
            shape = CircleShape
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.commentLineSpacing)
        ) {
            SkeletonBlock(
                modifier = Modifier
                    .width(PostDetailSkeletonDimens.authorBlockWidth)
                    .height(PostDetailSkeletonDimens.authorBlockHeight)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(TITLE_WIDTH_FRACTION)
                    .height(PostDetailSkeletonDimens.titleBlockHeight)
            )
        }
    }
}

@Composable
private fun SkeletonLead(modifier: Modifier = Modifier) {
    SkeletonBlock(
        modifier = modifier
            .fillMaxWidth()
            .height(PostDetailSkeletonDimens.leadBlockHeight)
    )
}

@Composable
private fun SkeletonReason(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.lineSpacing)
    ) {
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
}

@Composable
private fun SkeletonGuides(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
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
}

@Composable
private fun SkeletonThanks(modifier: Modifier = Modifier) {
    SkeletonBlock(
        modifier = modifier
            .fillMaxWidth()
            .height(PostDetailSkeletonDimens.thanksBlockHeight)
    )
}

@Composable
private fun SkeletonRelatedPosts(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostDetailSkeletonDimens.relatedPostSpacing)
    ) {
        SkeletonBlock(
            modifier = Modifier
                .width(PostDetailSkeletonDimens.labelBlockWidth)
                .height(PostDetailSkeletonDimens.labelBlockHeight)
        )

        repeat(RELATED_POST_COUNT) {
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PostDetailSkeletonDimens.relatedPostBlockHeight)
            )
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    PostDetailSkeletonDimens.titleRowSpacing
                )
            ) {
                SkeletonBlock(
                    modifier = Modifier.size(PostDetailSkeletonDimens.commentAvatarSize),
                    shape = CircleShape
                )

                Column(
                    modifier = Modifier.weight(1f),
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
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(PostDetailSkeletonDimens.blockRadius)
) {
    Box(
        modifier = modifier
            .clip(shape)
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