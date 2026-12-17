package com.neup.presentation.ui.postwrite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_write_subtitle
import com.neup.resources.post_write_title
import org.jetbrains.compose.resources.stringResource

private object PostWriteScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
}

@Composable
fun PostWriteScreen(modifier: Modifier = Modifier) {
    PostWriteContent(modifier = modifier)
}

@Composable
private fun PostWriteContent(modifier: Modifier = Modifier) {
    val layoutType = NeupTheme.layoutType

    val contentPadding = if (layoutType == NeupLayoutType.PHONE) {
        PaddingValues(
            start = PostWriteScreenDimens.phoneHorizontalPadding,
            top = PostWriteScreenDimens.phoneTopPadding,
            end = PostWriteScreenDimens.phoneHorizontalPadding,
            bottom = PostWriteScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = PostWriteScreenDimens.webHorizontalPadding,
            top = PostWriteScreenDimens.webTopPadding,
            end = PostWriteScreenDimens.webHorizontalPadding,
            bottom = PostWriteScreenDimens.webBottomPadding
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.post_write_title),
            subtitle = stringResource(Res.string.post_write_subtitle)
        )
    }
}

@Preview
@Composable
private fun PostWriteContentPreview() {
    NeupTheme {
        PostWriteContent()
    }
}