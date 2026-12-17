package com.neup.presentation.ui.notfound

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupPageHeader
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.not_found_code
import com.neup.resources.not_found_feed_button
import com.neup.resources.not_found_subtitle
import com.neup.resources.not_found_title
import org.jetbrains.compose.resources.stringResource

private object NotFoundScreenDimens {
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneVerticalPadding = 40.dp
    val codeHeaderSpacing = 8.dp
    val headerButtonSpacing = 24.dp
}

@Composable
fun NotFoundScreen(
    onFeedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NotFoundContent(
        onFeedClick = onFeedClick,
        modifier = modifier
    )
}

@Composable
private fun NotFoundContent(
    onFeedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutType = NeupTheme.layoutType
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val contentPadding = if (layoutType == NeupLayoutType.PHONE) {
        PaddingValues(
            horizontal = NotFoundScreenDimens.phoneHorizontalPadding,
            vertical = NotFoundScreenDimens.phoneVerticalPadding
        )
    } else {
        PaddingValues(
            horizontal = NotFoundScreenDimens.webHorizontalPadding,
            vertical = NotFoundScreenDimens.webVerticalPadding
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.not_found_code),
            color = colors.primaryDefault,
            style = typography.displayXlExtraBold
        )
        Spacer(modifier = Modifier.height(NotFoundScreenDimens.codeHeaderSpacing))
        NeupPageHeader(
            title = stringResource(Res.string.not_found_title),
            subtitle = stringResource(Res.string.not_found_subtitle),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        Spacer(modifier = Modifier.height(NotFoundScreenDimens.headerButtonSpacing))
        NeupButton(
            text = stringResource(Res.string.not_found_feed_button),
            onClick = onFeedClick
        )
    }
}

@Preview
@Composable
private fun NotFoundContentPreview() {
    NeupTheme {
        NotFoundContent(onFeedClick = {})
    }
}