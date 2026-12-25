package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.GuidePhotoEmbed
import com.neup.presentation.ui.feed.postdetail.GuideVideoEmbed
import com.neup.presentation.ui.feed.postdetail.model.PostGuideOpen
import com.neup.presentation.ui.feed.postdetail.model.PostGuideUiModel
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_guide_action_close
import com.neup.resources.post_guide_action_new_tab
import com.neup.resources.post_guide_action_open
import com.neup.resources.post_guide_open_youtube
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private object PostGuideRowDimens {
    val radius = 14.dp
    val borderWidth = 1.dp
    val webPadding = 18.dp
    val phonePadding = 14.dp
    val webSpacing = 16.dp
    val phoneSpacing = 12.dp
    val orderSize = 34.dp
    val textSpacing = 2.dp
    val embedLinkSpacing = 8.dp
    val hiddenEmbedSize = 0.dp
    const val VIDEO_ASPECT_RATIO = 16f / 9f
    const val PHOTO_ASPECT_RATIO = 4f / 3f
}

@Composable
fun PostGuideRow(
    guide: PostGuideUiModel,
    isEmbedVisible: Boolean,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(PostGuideRowDimens.radius)
    val padding = if (isPhone) {
        PostGuideRowDimens.phonePadding
    } else {
        PostGuideRowDimens.webPadding
    }
    val spacing = if (isPhone) {
        PostGuideRowDimens.phoneSpacing
    } else {
        PostGuideRowDimens.webSpacing
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyMdRegular
    } else {
        NeupTheme.typography.bodyXlRegular
    }
    val kindLabelRes = guide.format.labelRes()
    val actionLabelRes = guide.open.actionLabelRes(isExpanded)
    val onClick: (() -> Unit)? = when (val open = guide.open) {
        is PostGuideOpen.Video, is PostGuideOpen.Photo -> {
            { isExpanded = !isExpanded }
        }

        is PostGuideOpen.Link -> {
            { onLinkClick(open.url) }
        }

        PostGuideOpen.None -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostGuideRowDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = onClick != null) { onClick?.invoke() }
                .padding(padding),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(PostGuideRowDimens.orderSize)
                    .clip(CircleShape)
                    .background(NeupTheme.colors.surfaceInverse),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = guide.order.toString(),
                    color = NeupTheme.colors.textInverse,
                    style = NeupTheme.typography.bodyMdExtraBold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(PostGuideRowDimens.textSpacing)
            ) {
                kindLabelRes?.let {
                    Text(
                        text = stringResource(it),
                        color = NeupTheme.colors.textMuted,
                        style = NeupTheme.typography.captionLgExtraBold
                    )
                }
                Text(
                    text = guide.title,
                    style = titleStyle
                )
            }

            actionLabelRes?.let {
                Text(
                    text = stringResource(it),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgExtraBold
                )
            }
        }

        if (isExpanded) {
            GuideEmbedContent(
                open = guide.open,
                title = guide.title,
                isVisible = isEmbedVisible,
                onLinkClick = onLinkClick,
                modifier = Modifier.padding(
                    start = padding,
                    end = padding,
                    bottom = padding
                )
            )
        }
    }
}

@Composable
private fun GuideEmbedContent(
    open: PostGuideOpen,
    title: String,
    isVisible: Boolean,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val embedModifier = if (isVisible) {
        Modifier.fillMaxSize()
    } else {
        Modifier.size(PostGuideRowDimens.hiddenEmbedSize)
    }

    when (open) {
        is PostGuideOpen.Video -> {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(PostGuideRowDimens.embedLinkSpacing)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(PostGuideRowDimens.VIDEO_ASPECT_RATIO)
                ) {
                    GuideVideoEmbed(
                        embedUrl = open.embedUrl,
                        isPaused = !isVisible,
                        modifier = embedModifier
                    )
                }

                Text(
                    text = stringResource(Res.string.post_guide_open_youtube),
                    modifier = Modifier.clickable { onLinkClick(open.url) },
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgExtraBold
                )
            }
        }

        is PostGuideOpen.Photo -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .aspectRatio(PostGuideRowDimens.PHOTO_ASPECT_RATIO)
            ) {
                GuidePhotoEmbed(
                    url = open.url,
                    description = title,
                    modifier = embedModifier
                )
            }
        }

        is PostGuideOpen.Link, PostGuideOpen.None -> Unit
    }
}

private fun PostGuideOpen.actionLabelRes(isExpanded: Boolean): StringResource? = when (this) {
    is PostGuideOpen.Video, is PostGuideOpen.Photo -> {
        if (isExpanded) {
            Res.string.post_guide_action_close
        } else {
            Res.string.post_guide_action_open
        }
    }

    is PostGuideOpen.Link -> Res.string.post_guide_action_new_tab

    PostGuideOpen.None -> null
}

@Preview(name = "웹사이트")
@Composable
private fun PostGuideRowWebPreview() {
    NeupTheme {
        PostGuideRow(
            guide = DummyData.dummyPostDetail.guides.first(),
            isEmbedVisible = true,
            onLinkClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostGuideRowPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostGuideRow(
            guide = DummyData.dummyPostDetail.guides.first(),
            isEmbedVisible = true,
            onLinkClick = {}
        )
    }
}