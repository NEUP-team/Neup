package com.neup.presentation.ui.mypage.settings.component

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
import com.neup.resources.settings_logout_button
import com.neup.resources.settings_nickname_button
import com.neup.resources.settings_withdrawal_button
import org.jetbrains.compose.resources.stringResource

private object SettingsAccountActionsDimens {
    val minHeight = 44.dp
    val spacing = 22.dp
}

@Composable
fun SettingsAccountActions(
    isNicknameConfirmed: Boolean,
    isActionEnabled: Boolean,
    onNicknameClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onWithdrawalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SettingsAccountActionsDimens.spacing)
    ) {
        if (!isNicknameConfirmed) {
            SettingsAccountAction(
                text = stringResource(Res.string.settings_nickname_button),
                enabled = true,
                onClick = onNicknameClick
            )
        }

        SettingsAccountAction(
            text = stringResource(Res.string.settings_logout_button),
            enabled = isActionEnabled,
            onClick = onLogoutClick
        )
        SettingsAccountAction(
            text = stringResource(Res.string.settings_withdrawal_button),
            enabled = isActionEnabled,
            onClick = onWithdrawalClick
        )
    }
}

@Composable
private fun SettingsAccountAction(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = SettingsAccountActionsDimens.minHeight)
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
private fun SettingsAccountActionsPreview() {
    NeupTheme {
        Column {
            SettingsAccountActions(
                isNicknameConfirmed = true,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
            SettingsAccountActions(
                isNicknameConfirmed = false,
                isActionEnabled = true,
                onNicknameClick = {},
                onLogoutClick = {},
                onWithdrawalClick = {}
            )
        }
    }
}