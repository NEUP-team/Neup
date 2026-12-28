package com.neup.presentation.ui.feed.postdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun GuideVideoEmbed(
    embedUrl: String,
    isDialogVisible: Boolean,
    modifier: Modifier = Modifier
)

@Composable
expect fun GuidePhotoEmbed(
    url: String,
    description: String,
    modifier: Modifier = Modifier
)