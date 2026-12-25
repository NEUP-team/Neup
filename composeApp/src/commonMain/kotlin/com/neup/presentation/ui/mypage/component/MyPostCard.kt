package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
import com.neup.presentation.ui.feed.component.surfaceColor
import com.neup.presentation.ui.feed.component.textColor
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.model.postTitleRes
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.post_hidden_badge
import com.neup.resources.post_thanks_count
import org.jetbrains.compose.resources.stringResource

private object MyPostCardDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val headerSpacing = 6.dp
    val titleTopPadding = 4.dp
    val thanksTopPadding = 8.dp
}

@Composable
fun MyPostCard(
    post: MyPostUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) MyPostCardDimens.phoneRadius else MyPostCardDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val padding = if (isPhone) MyPostCardDimens.phonePadding else MyPostCardDimens.webPadding
    val categoryStyle = if (isPhone) {
        NeupTheme.typography.captionMdExtraBold
    } else {
        NeupTheme.typography.captionLgExtraBold
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyLgBold
    } else {
        NeupTheme.typography.bodyXlBold
    }
    val thanksStyle = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }
    val categoryLabelRes = post.category.labelRes()
    val titleRes = postTitleRes(post.subjectName)
    val thanksCountText = formatCount(post.thanksCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = MyPostCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .background(post.category.surfaceColor())
            .clickable(onClick = onClick)
            .padding(padding)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MyPostCardDimens.headerSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            categoryLabelRes?.let {
                Text(
                    text = stringResource(it),
                    color = post.category.textColor(),
                    style = categoryStyle
                )
            }

            if (post.isHidden) {
                NeupBadge(
                    text = stringResource(Res.string.post_hidden_badge),
                    color = NeupBadgeColor.NEUTRAL
                )
            }
        }

        Text(
            text = stringResource(titleRes, post.subjectName),
            modifier = Modifier.padding(top = MyPostCardDimens.titleTopPadding),
            style = titleStyle
        )
        Text(
            text = stringResource(Res.string.post_thanks_count, thanksCountText),
            modifier = Modifier.padding(top = MyPostCardDimens.thanksTopPadding),
            color = NeupTheme.colors.textSubtle,
            style = thanksStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPostCardWebPreview() {
    NeupTheme {
        MyPostCard(
            post = DummyData.dummyMyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPostCardPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPostCard(
            post = DummyData.dummyMyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "모르는 종류")
@Composable
private fun MyPostCardUnknownPreview() {
    NeupTheme {
        MyPostCard(
            post = DummyData.dummyMyPosts.first().copy(category = PostCategory.UNKNOWN),
            onClick = {}
        )
    }
}

@Preview(name = "숨겨진 글")
@Composable
private fun MyPostCardHiddenPreview() {
    NeupTheme {
        MyPostCard(
            post = DummyData.dummyMyPosts.first().copy(isHidden = true),
            onClick = {}
        )
    }
}