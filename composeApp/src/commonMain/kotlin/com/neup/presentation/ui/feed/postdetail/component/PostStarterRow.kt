package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import com.neup.presentation.ui.feed.postdetail.StarterPhotoEmbed
import com.neup.presentation.ui.feed.postdetail.StarterVideoEmbed
import com.neup.presentation.ui.feed.postdetail.model.PostStarterOpen
import com.neup.presentation.ui.feed.postdetail.model.PostStarterUiModel
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_starter_action_close
import com.neup.resources.post_starter_action_new_tab
import com.neup.resources.post_starter_action_open
import com.neup.resources.post_starter_open_youtube
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private object PostStarterRowDimens {
    val radius = 14.dp
    val borderWidth = 1.dp
    val webPadding = 18.dp
    val phonePadding = 14.dp
    val webSpacing = 16.dp
    val phoneSpacing = 12.dp
    val orderSize = 34.dp
    val textSpacing = 2.dp
    val embedLinkSpacing = 8.dp
    const val VIDEO_ASPECT_RATIO = 16f / 9f
    const val PHOTO_ASPECT_RATIO = 4f / 3f
}

@Composable
fun PostStarterRow(
    starter: PostStarterUiModel,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(PostStarterRowDimens.radius)
    val padding = if (isPhone) {
        PostStarterRowDimens.phonePadding
    } else {
        PostStarterRowDimens.webPadding
    }
    val spacing = if (isPhone) {
        PostStarterRowDimens.phoneSpacing
    } else {
        PostStarterRowDimens.webSpacing
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyMdRegular
    } else {
        NeupTheme.typography.bodyXlRegular
    }
    val kindLabelRes = starter.kind.labelRes()
    val actionLabelRes = starter.open.actionLabelRes(isExpanded)
    val onClick: (() -> Unit)? = when (val open = starter.open) {
        is PostStarterOpen.Video, is PostStarterOpen.Photo -> {
            { isExpanded = !isExpanded }
        }

        is PostStarterOpen.Link -> {
            { onLinkClick(open.url) }
        }

        PostStarterOpen.None -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = PostStarterRowDimens.borderWidth,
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
                    .size(PostStarterRowDimens.orderSize)
                    .clip(CircleShape)
                    .background(NeupTheme.colors.surfaceInverse),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = starter.order.toString(),
                    color = NeupTheme.colors.textInverse,
                    style = NeupTheme.typography.bodyMdExtraBold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(PostStarterRowDimens.textSpacing)
            ) {
                kindLabelRes?.let {
                    Text(
                        text = stringResource(it),
                        color = NeupTheme.colors.textMuted,
                        style = NeupTheme.typography.captionLgExtraBold
                    )
                }
                Text(
                    text = starter.title,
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
            StarterEmbedContent(
                open = starter.open,
                title = starter.title,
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
private fun StarterEmbedContent(
    open: PostStarterOpen,
    title: String,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (open) {
        is PostStarterOpen.Video -> {
            Column(
                modifier = modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(PostStarterRowDimens.embedLinkSpacing)
            ) {
                StarterVideoEmbed(
                    embedUrl = open.embedUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(PostStarterRowDimens.VIDEO_ASPECT_RATIO)
                )
                Text(
                    text = stringResource(Res.string.post_starter_open_youtube),
                    modifier = Modifier.clickable { onLinkClick(open.url) },
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgExtraBold
                )
            }
        }

        is PostStarterOpen.Photo -> {
            StarterPhotoEmbed(
                url = open.url,
                description = title,
                modifier = modifier
                    .fillMaxWidth()
                    .aspectRatio(PostStarterRowDimens.PHOTO_ASPECT_RATIO)
            )
        }

        is PostStarterOpen.Link, PostStarterOpen.None -> Unit
    }
}

private fun PostStarterOpen.actionLabelRes(isExpanded: Boolean): StringResource? = when (this) {
    is PostStarterOpen.Video, is PostStarterOpen.Photo -> {
        if (isExpanded) {
            Res.string.post_starter_action_close
        } else {
            Res.string.post_starter_action_open
        }
    }

    is PostStarterOpen.Link -> Res.string.post_starter_action_new_tab

    PostStarterOpen.None -> null
}

@Preview(name = "웹사이트")
@Composable
private fun PostStarterRowWebPreview() {
    NeupTheme {
        PostStarterRow(
            starter = DummyData.dummyPostDetail.starters.first(),
            onLinkClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostStarterRowPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostStarterRow(
            starter = DummyData.dummyPostDetail.starters.first(),
            onLinkClick = {}
        )
    }
}