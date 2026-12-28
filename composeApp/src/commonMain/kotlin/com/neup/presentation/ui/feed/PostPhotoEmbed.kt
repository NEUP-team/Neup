package com.neup.presentation.ui.feed

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PostPhotoEmbed(
    url: String,
    description: String,
    onLoadFail: () -> Unit,
    modifier: Modifier = Modifier
)