package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyPageStatCardDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val valueTopPadding = 4.dp
}

@Composable
fun MyPageStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) MyPageStatCardDimens.phoneRadius else MyPageStatCardDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val padding = if (isPhone) {
        MyPageStatCardDimens.phonePadding
    } else {
        MyPageStatCardDimens.webPadding
    }
    val labelStyle = if (isPhone) {
        NeupTheme.typography.captionMdBold
    } else {
        NeupTheme.typography.captionLgBold
    }
    val valueStyle = if (isPhone) {
        NeupTheme.typography.headingSmExtraBold
    } else {
        NeupTheme.typography.headingLgExtraBold
    }

    Column(
        modifier = modifier
            .border(
                width = MyPageStatCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .padding(padding)
    ) {
        Text(
            text = label,
            color = NeupTheme.colors.textMuted,
            style = labelStyle
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = MyPageStatCardDimens.valueTopPadding),
            style = valueStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageStatCardWebPreview() {
    NeupTheme {
        MyPageStatCard(
            label = "내 소개 덕분에 빠진 사람",
            value = "5명"
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageStatCardPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageStatCard(
            label = "내 소개 덕분에 빠진 사람",
            value = "5명"
        )
    }
}