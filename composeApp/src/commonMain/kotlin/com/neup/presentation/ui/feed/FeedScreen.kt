package com.neup.presentation.ui.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupPageHeaderSize
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.feed_subtitle
import com.neup.resources.feed_title
import org.jetbrains.compose.resources.stringResource

private object FeedScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
}

@Composable
fun FeedScreen(modifier: Modifier = Modifier) {
    FeedContent(modifier = modifier)
}

@Composable
private fun FeedContent(modifier: Modifier = Modifier) {
    val layoutType = NeupTheme.layoutType

    val contentPadding = if (layoutType == NeupLayoutType.PHONE) {
        PaddingValues(
            start = FeedScreenDimens.phoneHorizontalPadding,
            top = FeedScreenDimens.phoneTopPadding,
            end = FeedScreenDimens.phoneHorizontalPadding,
            bottom = FeedScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = FeedScreenDimens.webHorizontalPadding,
            top = FeedScreenDimens.webTopPadding,
            end = FeedScreenDimens.webHorizontalPadding,
            bottom = FeedScreenDimens.webBottomPadding
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.feed_title),
            subtitle = stringResource(Res.string.feed_subtitle),
            size = NeupPageHeaderSize.LARGE
        )
    }
}

@Preview
@Composable
private fun FeedContentPreview() {
    NeupTheme {
        FeedContent()
    }
}