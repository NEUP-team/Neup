package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.component.surfaceColor
import com.neup.presentation.ui.feed.component.textColor
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.hasFinalConsonant
import com.neup.resources.Res
import com.neup.resources.post_title_eul
import com.neup.resources.post_title_reul
import org.jetbrains.compose.resources.stringResource

private object RelatedPostCardDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val titleTopPadding = 4.dp
    val hooksTopPadding = 8.dp
}

private const val HOOK_SEPARATOR = ", "

@Composable
fun RelatedPostCard(
    post: PostUiModel,
    matchedHooks: List<PostHook>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) RelatedPostCardDimens.phoneRadius else RelatedPostCardDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val padding = if (isPhone) {
        RelatedPostCardDimens.phonePadding
    } else {
        RelatedPostCardDimens.webPadding
    }
    val categoryStyle = if (isPhone) {
        NeupTheme.typography.captionMdExtraBold
    } else {
        NeupTheme.typography.captionLgExtraBold
    }
    val hooksStyle = if (isPhone) {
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
    val hookLabels = matchedHooks.mapNotNull { it.labelRes() }.map { stringResource(it) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = RelatedPostCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .background(post.category.surfaceColor())
            .clickable(onClick = onClick)
            .padding(padding)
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
            modifier = Modifier.padding(top = RelatedPostCardDimens.titleTopPadding),
            style = NeupTheme.typography.bodyLgBold
        )
        Text(
            text = hookLabels.joinToString(HOOK_SEPARATOR),
            modifier = Modifier.padding(top = RelatedPostCardDimens.hooksTopPadding),
            color = NeupTheme.colors.textSubtle,
            style = hooksStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun RelatedPostCardWebPreview() {
    val post = DummyData.dummyRelatedPosts.items.first()

    NeupTheme {
        RelatedPostCard(
            post = post,
            matchedHooks = post.hooks,
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun RelatedPostCardPhonePreview() {
    val post = DummyData.dummyRelatedPosts.items.first()

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        RelatedPostCard(
            post = post,
            matchedHooks = post.hooks,
            onClick = {}
        )
    }
}