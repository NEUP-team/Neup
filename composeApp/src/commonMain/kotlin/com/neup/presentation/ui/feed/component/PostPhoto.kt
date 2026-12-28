package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.feed.PostPhotoEmbed
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostPhotoDimens {
    val webHeight = 440.dp
    val radius = 14.dp
}

private const val PHONE_ASPECT_RATIO = 4f / 3f

@Composable
fun PostPhoto(
    url: String,
    description: String,
    onLoadFail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sizeModifier = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        Modifier.aspectRatio(PHONE_ASPECT_RATIO)
    } else {
        Modifier.height(PostPhotoDimens.webHeight)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(sizeModifier)
            .clip(RoundedCornerShape(PostPhotoDimens.radius))
            .background(NeupTheme.colors.surfaceSubtle)
    ) {
        PostPhotoEmbed(
            url = url,
            description = description,
            onLoadFail = onLoadFail,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostPhotoWebPreview() {
    NeupTheme {
        PostPhoto(
            url = "https://example.com/knitting.jpg",
            description = "뜨개질",
            onLoadFail = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostPhotoPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostPhoto(
            url = "https://example.com/knitting.jpg",
            description = "뜨개질",
            onLoadFail = {}
        )
    }
}