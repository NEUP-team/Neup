package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.my_page_logout_button
import com.neup.resources.my_page_nickname_button
import com.neup.resources.my_page_withdrawal_button
import org.jetbrains.compose.resources.stringResource

private object MyPageAccountActionsDimens {
    val minHeight = 44.dp
    val spacing = 22.dp
}

@Composable
fun MyPageAccountActions(
    isNicknameConfirmed: Boolean,
    isActionEnabled: Boolean,
    onNicknameClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MyPageAccountActionsDimens.spacing)
    ) {
        if (!isNicknameConfirmed) {
            MyPageAccountAction(
                text = stringResource(Res.string.my_page_nickname_button),
                enabled = true,
                onClick = onNicknameClick
            )
        }

        MyPageAccountAction(
            text = stringResource(Res.string.my_page_logout_button),
            enabled = isActionEnabled,
            onClick = onLogoutClick
        )
        MyPageAccountAction(
            text = stringResource(Res.string.my_page_withdrawal_button),
            enabled = isActionEnabled,
            onClick = onWithdrawalClick
        )
    }
}

@Composable
private fun MyPageAccountAction(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = MyPageAccountActionsDimens.minHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
    }
}

@Preview
@Composable
private fun MyPageAccountActionsPreview() {
    NeupTheme {
        Column {
            MyPageAccountActions(
                isNicknameConfirmed = true,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
            MyPageAccountActions(
                isNicknameConfirmed = false,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
        }
    }
}