package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_logout_button
import com.neup.resources.my_page_nickname_button
import com.neup.resources.my_page_withdrawal_button
import org.jetbrains.compose.resources.stringResource

private object MyPageProfileRowDimens {
    val minHeight = 44.dp
    val spacing = 12.dp
}

@Composable
fun MyPageProfileRow(
    nickname: String?,
    isNicknameConfirmed: Boolean,
    isActionEnabled: Boolean,
    onNicknameClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.heightIn(min = MyPageProfileRowDimens.minHeight),
        horizontalArrangement = Arrangement.spacedBy(MyPageProfileRowDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (nickname != null) {
            Text(
                text = nickname,
                modifier = Modifier.weight(weight = 1f, fill = false),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = NeupTheme.typography.bodyLgBold
            )
        }

        if (!isNicknameConfirmed) {
            NeupButton(
                text = stringResource(Res.string.my_page_nickname_button),
                onClick = onNicknameClick,
                color = NeupButtonColor.SECONDARY
            )
        }

        NeupButton(
            text = stringResource(Res.string.my_page_logout_button),
            onClick = onLogoutClick,
            color = NeupButtonColor.SECONDARY,
            enabled = isActionEnabled
        )

        Text(
            text = stringResource(Res.string.my_page_withdrawal_button),
            modifier = Modifier.clickable(
                interactionSource = null,
                indication = null,
                enabled = isActionEnabled,
                onClick = onWithdrawalClick
            ),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.captionLgExtraBold
        )
    }
}

@Preview
@Composable
private fun MyPageProfileRowPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MyPageProfileRow(
                nickname = "뜨개구리",
                isNicknameConfirmed = true,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
            MyPageProfileRow(
                nickname = "포근한수달4821",
                isNicknameConfirmed = false,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
        }
    }
}