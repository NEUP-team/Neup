package com.neup.presentation.ui.mypage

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
import com.neup.resources.menu_my_page
import org.jetbrains.compose.resources.stringResource

private object MyPageScreenDimens {
    val webHorizontalPadding = 24.dp
    val webTopPadding = 40.dp
    val webBottomPadding = 64.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 20.dp
    val phoneBottomPadding = 24.dp
}

@Composable
fun MyPageScreen(modifier: Modifier = Modifier) {
    MyPageContent(modifier = modifier)
}

@Composable
private fun MyPageContent(modifier: Modifier = Modifier) {
    val layoutType = NeupTheme.layoutType

    val contentPadding = if (layoutType == NeupLayoutType.PHONE) {
        PaddingValues(
            start = MyPageScreenDimens.phoneHorizontalPadding,
            top = MyPageScreenDimens.phoneTopPadding,
            end = MyPageScreenDimens.phoneHorizontalPadding,
            bottom = MyPageScreenDimens.phoneBottomPadding
        )
    } else {
        PaddingValues(
            start = MyPageScreenDimens.webHorizontalPadding,
            top = MyPageScreenDimens.webTopPadding,
            end = MyPageScreenDimens.webHorizontalPadding,
            bottom = MyPageScreenDimens.webBottomPadding
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        NeupPageHeader(
            title = stringResource(Res.string.menu_my_page)
        )
    }
}

@Preview
@Composable
private fun MyPageContentPreview() {
    NeupTheme {
        MyPageContent()
    }
}