package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_nickname_button
import org.jetbrains.compose.resources.stringResource

private object MyPageProfileRowDimens {
    val minHeight = 44.dp
}

@Composable
fun MyPageProfileRow(
    nickname: String?,
    onNicknameClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.heightIn(min = MyPageProfileRowDimens.minHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (nickname == null) {
            NeupButton(
                text = stringResource(Res.string.my_page_nickname_button),
                onClick = onNicknameClick,
                color = NeupButtonColor.SECONDARY
            )
        } else {
            Text(
                text = nickname,
                style = NeupTheme.typography.bodyLgBold
            )
        }
    }
}

@Preview
@Composable
private fun MyPageProfileRowPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MyPageProfileRow(
                nickname = "뜨개구리",
                onNicknameClick = {}
            )
            MyPageProfileRow(
                nickname = null,
                onNicknameClick = {}
            )
        }
    }
}