package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.component.PostHookTag
import com.neup.presentation.ui.feed.component.surfaceColor
import com.neup.presentation.ui.feed.component.textColor
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.hasFinalConsonant
import com.neup.resources.Res
import com.neup.resources.post_title_eul
import com.neup.resources.post_title_reul
import com.neup.resources.post_write_preview_reason_empty
import com.neup.resources.post_write_preview_subject_name_empty
import org.jetbrains.compose.resources.stringResource

private object PostWritePreviewCardDimens {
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
}

private const val REASON_MAX_LINES = 3

@Composable
fun PostWritePreviewCard(
    subjectName: String,
    category: PostCategory?,
    reason: String,
    hooks: List<PostHook>,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) {
        PostWritePreviewCardDimens.phoneRadius
    } else {
        PostWritePreviewCardDimens.webRadius
    }
    val shape = RoundedCornerShape(radius)
    val headerPadding = if (isPhone) {
        PostWritePreviewCardDimens.phoneHeaderPadding
    } else {
        PostWritePreviewCardDimens.webHeaderPadding
    }
    val headerSpacing = if (isPhone) {
        PostWritePreviewCardDimens.phoneHeaderSpacing
    } else {
        PostWritePreviewCardDimens.webHeaderSpacing
    }
    val bodyPadding = if (isPhone) {
        PostWritePreviewCardDimens.phoneBodyPadding
    } else {
        PostWritePreviewCardDimens.webBodyPadding
    }
    val hookRowTopPadding = if (isPhone) {
        PostWritePreviewCardDimens.phoneHookRowTopPadding
    } else {
        PostWritePreviewCardDimens.webHookRowTopPadding
    }
    val categoryStyle = if (isPhone) {
        NeupTheme.typography.captionMdExtraBold
    } else {
        NeupTheme.typography.captionLgExtraBold
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyXlBold
    } else {
        NeupTheme.typography.headingSmExtraBold
    }
    val reasonStyle = if (isPhone) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }
    val previewCategory = category ?: PostCategory.UNKNOWN
    val categoryLabelRes = previewCategory.labelRes()
    val titleRes = if (subjectName.hasFinalConsonant()) {
        Res.string.post_title_eul
    } else {
        Res.string.post_title_reul
    }
    val titleText = if (subjectName.isBlank()) {
        stringResource(Res.string.post_write_preview_subject_name_empty)
    } else {
        stringResource(titleRes, subjectName)
    }
    val reasonText = if (reason.isBlank()) {
        stringResource(Res.string.post_write_preview_reason_empty)
    } else {
        reason
    }
    val hookLabelResList = hooks.mapNotNull { it.labelRes() }
    val hookArrangement = Arrangement.spacedBy(PostWritePreviewCardDimens.hookSpacing)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostWritePreviewCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(previewCategory.surfaceColor())
                .padding(headerPadding),
            verticalArrangement = Arrangement.spacedBy(headerSpacing)
        ) {
            categoryLabelRes?.let {
                Text(
                    text = stringResource(it),
                    color = previewCategory.textColor(),
                    style = categoryStyle
                )
            }
            Text(
                text = titleText,
                style = titleStyle
            )
        }

        Column(modifier = Modifier.padding(bodyPadding)) {
            Text(
                text = reasonText,
                overflow = TextOverflow.Ellipsis,
                maxLines = REASON_MAX_LINES,
                style = reasonStyle
            )

            if (hookLabelResList.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(top = hookRowTopPadding),
                    horizontalArrangement = hookArrangement,
                    verticalArrangement = hookArrangement
                ) {
                    hookLabelResList.forEach { labelRes ->
                        PostHookTag(label = stringResource(labelRes))
                    }
                }
            }
        }
    }
}

@Preview(name = "빈 폼")
@Composable
private fun PostWritePreviewCardEmptyPreview() {
    NeupTheme {
        PostWritePreviewCard(
            subjectName = "",
            category = null,
            reason = "",
            hooks = emptyList()
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostWritePreviewCardWebPreview() {
    val post = DummyData.dummyPosts.first()

    NeupTheme {
        PostWritePreviewCard(
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostWritePreviewCardPhonePreview() {
    val post = DummyData.dummyPosts.first()

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostWritePreviewCard(
            subjectName = post.subjectName,
            category = post.category,
            reason = post.reason,
            hooks = post.hooks
        )
    }
}