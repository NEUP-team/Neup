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
import com.neup.presentation.ui.feed.model.PostMediaType
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostPhotoDimens {
    val webHeight = 440.dp
    val radius = 14.dp
}

private const val CARD_ASPECT_RATIO = 4f / 3f

@Composable
fun PostPhoto(
    url: String,
    description: String,
    onLoadFail: () -> Unit,
    modifier: Modifier = Modifier,
    type: PostMediaType = PostMediaType.WIDE
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val sizeModifier = if (isPhone || type == PostMediaType.CARD) {
        Modifier.aspectRatio(CARD_ASPECT_RATIO)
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

@Preview(name = "카드")
@Composable
private fun PostPhotoCardPreview() {
    NeupTheme {
        PostPhoto(
            url = "https://example.com/knitting.jpg",
            description = "뜨개질",
            onLoadFail = {},
            type = PostMediaType.CARD
        )
    }
}