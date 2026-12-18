package com.neup.presentation.ui.feed.postdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun StarterVideoEmbed(
    embedUrl: String,
    modifier: Modifier = Modifier
)

@Composable
expect fun StarterPhotoEmbed(
    url: String,
    description: String,
    modifier: Modifier = Modifier
)