package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.presentation.util.hasFinalConsonant
import com.neup.resources.Res
import com.neup.resources.post_category_character
import com.neup.resources.post_category_goods
import com.neup.resources.post_category_hobby
import com.neup.resources.post_category_idol
import com.neup.resources.post_hook_comfort
import com.neup.resources.post_hook_cuteness
import com.neup.resources.post_hook_growth_story
import com.neup.resources.post_hook_handmade_joy
import com.neup.resources.post_hook_overwhelming_skill
import com.neup.resources.post_hook_relationship
import com.neup.resources.post_hook_twist_charm
import com.neup.resources.post_hook_worldview
import com.neup.resources.post_thanks_count
import com.neup.resources.post_title_eul
import com.neup.resources.post_title_reul
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private object PostCardDimens {
    val webRadius = 18.dp
    val phoneRadius = 16.dp
    val borderWidth = 1.dp
    val webHeaderPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 18.dp)
    val phoneHeaderPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val webHeaderSpacing = 6.dp
    val phoneHeaderSpacing = 4.dp
    val webBodyPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 18.dp)
    val phoneBodyPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 14.dp)
    val webHookRowTopPadding = 12.dp
    val phoneHookRowTopPadding = 10.dp
    val hookSpacing = 6.dp
    val webFooterTopPadding = 16.dp
    val phoneFooterTopPadding = 12.dp
    val footerSpacing = 12.dp
    val hookTagRadius = 13.dp
    val webHookTagPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp)
    val phoneHookTagPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
}

private const val REASON_MAX_LINES = 3

@Composable
fun PostCard(
    post: PostUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) PostCardDimens.phoneRadius else PostCardDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val headerPadding = if (isPhone) {
        PostCardDimens.phoneHeaderPadding
    } else {
        PostCardDimens.webHeaderPadding
    }
    val headerSpacing = if (isPhone) {
        PostCardDimens.phoneHeaderSpacing
    } else {
        PostCardDimens.webHeaderSpacing
    }
    val bodyPadding = if (isPhone) {
        PostCardDimens.phoneBodyPadding
    } else {
        PostCardDimens.webBodyPadding
    }
    val hookRowTopPadding = if (isPhone) {
        PostCardDimens.phoneHookRowTopPadding
    } else {
        PostCardDimens.webHookRowTopPadding
    }
    val footerTopPadding = if (isPhone) {
        PostCardDimens.phoneFooterTopPadding
    } else {
        PostCardDimens.webFooterTopPadding
    }
    val categoryStyle = if (isPhone) {
        NeupTheme.typography.captionMdExtraBold
    } else {
        NeupTheme.typography.captionLgExtraBold
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyLgBold
    } else {
        NeupTheme.typography.headingSmExtraBold
    }
    val reasonStyle = if (isPhone) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }
    val footerStyle = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }
    val categoryLabelRes = post.category.labelRes()
    val titleRes = if (post.subjectName.hasFinalConsonant()) {
        Res.string.post_title_eul
    } else {
        Res.string.post_title_reul
    }
    val hookLabelResList = post.hooks.mapNotNull { it.labelRes() }
    val thanksCountText = formatCount(post.thanksCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(post.category.surfaceColor())
                .padding(headerPadding),
            verticalArrangement = Arrangement.spacedBy(headerSpacing)
        ) {
            categoryLabelRes?.let {
                Text(
                    text = stringResource(it),
                    color = post.category.textColor(),
                    style = categoryStyle
                )
            }
            Text(
                text = stringResource(titleRes, post.subjectName),
                style = titleStyle
            )
        }

        Column(modifier = Modifier.padding(bodyPadding)) {
            Text(
                text = post.reason,
                overflow = TextOverflow.Ellipsis,
                maxLines = REASON_MAX_LINES,
                style = reasonStyle
            )

            if (hookLabelResList.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(top = hookRowTopPadding),
                    horizontalArrangement = Arrangement.spacedBy(PostCardDimens.hookSpacing),
                    verticalArrangement = Arrangement.spacedBy(PostCardDimens.hookSpacing)
                ) {
                    hookLabelResList.forEach { labelRes ->
                        PostHookTag(label = stringResource(labelRes))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = footerTopPadding),
                horizontalArrangement = Arrangement.spacedBy(PostCardDimens.footerSpacing)
            ) {
                Text(
                    text = post.authorNickname,
                    modifier = Modifier.weight(1f),
                    color = NeupTheme.colors.textMuted,
                    style = footerStyle
                )
                Text(
                    text = stringResource(Res.string.post_thanks_count, thanksCountText),
                    color = NeupTheme.colors.textMuted,
                    style = footerStyle
                )
            }
        }
    }
}

@Composable
private fun PostHookTag(
    label: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(PostCardDimens.hookTagRadius)
    val padding = if (isPhone) {
        PostCardDimens.phoneHookTagPadding
    } else {
        PostCardDimens.webHookTagPadding
    }
    val style = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }

    Text(
        text = label,
        modifier = modifier
            .border(
                width = PostCardDimens.borderWidth,
                color = NeupTheme.colors.borderTag,
                shape = shape
            )
            .padding(padding),
        color = NeupTheme.colors.textSubtle,
        style = style
    )
}

private fun PostCategory.labelRes(): StringResource? = when (this) {
    PostCategory.IDOL -> Res.string.post_category_idol
    PostCategory.CHARACTER -> Res.string.post_category_character
    PostCategory.HOBBY -> Res.string.post_category_hobby
    PostCategory.GOODS -> Res.string.post_category_goods
    PostCategory.UNKNOWN -> null
}

@Composable
private fun PostCategory.surfaceColor(): Color = when (this) {
    PostCategory.IDOL -> NeupTheme.colors.categoryIdolSurface
    PostCategory.CHARACTER -> NeupTheme.colors.categoryCharacterSurface
    PostCategory.HOBBY -> NeupTheme.colors.categoryHobbySurface
    PostCategory.GOODS -> NeupTheme.colors.categoryGoodsSurface
    PostCategory.UNKNOWN -> NeupTheme.colors.surfaceSubtle
}

@Composable
private fun PostCategory.textColor(): Color = when (this) {
    PostCategory.IDOL -> NeupTheme.colors.categoryIdolText
    PostCategory.CHARACTER -> NeupTheme.colors.categoryCharacterText
    PostCategory.HOBBY -> NeupTheme.colors.categoryHobbyText
    PostCategory.GOODS -> NeupTheme.colors.categoryGoodsText
    PostCategory.UNKNOWN -> NeupTheme.colors.textMuted
}

private fun PostHook.labelRes(): StringResource? = when (this) {
    PostHook.GROWTH_STORY -> Res.string.post_hook_growth_story
    PostHook.TWIST_CHARM -> Res.string.post_hook_twist_charm
    PostHook.OVERWHELMING_SKILL -> Res.string.post_hook_overwhelming_skill
    PostHook.RELATIONSHIP -> Res.string.post_hook_relationship
    PostHook.CUTENESS -> Res.string.post_hook_cuteness
    PostHook.HANDMADE_JOY -> Res.string.post_hook_handmade_joy
    PostHook.WORLDVIEW -> Res.string.post_hook_worldview
    PostHook.COMFORT -> Res.string.post_hook_comfort
    PostHook.UNKNOWN -> null
}

@Preview(name = "웹사이트")
@Composable
private fun PostCardWebPreview() {
    NeupTheme {
        PostCard(
            post = DummyData.dummyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostCardPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostCard(
            post = DummyData.dummyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "모르는 종류·빠지는 포인트")
@Composable
private fun PostCardUnknownPreview() {
    NeupTheme {
        PostCard(
            post = DummyData.dummyPosts.first().copy(
                category = PostCategory.UNKNOWN,
                hooks = listOf(PostHook.UNKNOWN, PostHook.COMFORT)
            ),
            onClick = {}
        )
    }
}