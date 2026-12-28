package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyPageStatItemDimens {
    val valueTopPadding = 2.dp
}

@Composable
fun MyPageStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val labelStyle = if (isPhone) {
        NeupTheme.typography.captionLgRegular
    } else {
        NeupTheme.typography.bodySmRegular
    }
    val valueStyle = if (isPhone) {
        NeupTheme.typography.headingSmExtraBold
    } else {
        NeupTheme.typography.headingMdExtraBold
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            color = NeupTheme.colors.textMuted,
            style = labelStyle
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = MyPageStatItemDimens.valueTopPadding),
            style = valueStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageStatItemWebPreview() {
    NeupTheme {
        MyPageStatItem(
            label = "덕분에 빠진 사람",
            value = "5명"
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageStatItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageStatItem(
            label = "덕분에 빠진 사람",
            value = "5명"
        )
    }
}