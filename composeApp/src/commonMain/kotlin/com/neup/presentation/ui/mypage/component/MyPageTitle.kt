package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.menu_my_page
import com.neup.resources.my_page_title
import org.jetbrains.compose.resources.stringResource

private object MyPageTitleDimens {
    val spacing = 14.dp
}

@Composable
fun MyPageTitle(
    nickname: String?,
    modifier: Modifier = Modifier
) {
    val titleText = if (nickname != null) {
        stringResource(Res.string.my_page_title, nickname)
    } else {
        stringResource(Res.string.menu_my_page)
    }

    val titleStyle = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        NeupTheme.typography.headingMdExtraBold
    } else {
        NeupTheme.typography.headingLgExtraBold
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MyPageTitleDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        nickname?.let { NeupAvatar(nickname = it) }

        Text(
            text = titleText,
            modifier = Modifier.weight(weight = 1f, fill = false),
            style = titleStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageTitleWebPreview() {
    NeupTheme {
        MyPageTitle(nickname = "뜨개구리")
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageTitlePhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageTitle(nickname = "뜨개구리")
    }
}

@Preview(name = "닉네임 없음")
@Composable
private fun MyPageTitleEmptyPreview() {
    NeupTheme {
        MyPageTitle(nickname = null)
    }
}