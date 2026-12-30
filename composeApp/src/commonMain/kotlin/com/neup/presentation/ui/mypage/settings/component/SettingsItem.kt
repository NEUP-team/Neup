package com.neup.presentation.ui.mypage.settings.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_chevron_right
import org.jetbrains.compose.resources.painterResource

private object SettingsItemDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val contentMinHeight = 45.dp
    val spacing = 12.dp
    val iconSize = 24.dp
}

@Composable
fun SettingsItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    isArrowVisible: Boolean = false,
    checked: Boolean? = null,
    enabled: Boolean = true
) {
    val padding = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        SettingsItemDimens.phonePadding
    } else {
        SettingsItemDimens.webPadding
    }

    val clickModifier = if (checked == null) {
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    } else {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = { onClick() }
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier)
            .padding(padding)
            .heightIn(min = SettingsItemDimens.contentMinHeight),
        horizontalArrangement = Arrangement.spacedBy(SettingsItemDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = NeupTheme.typography.bodyLgRegular
            )
            value?.let {
                Text(
                    text = it,
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.bodySmRegular
                )
            }
        }

        if (isArrowVisible) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(SettingsItemDimens.iconSize),
                tint = NeupTheme.colors.textMuted
            )
        }

        checked?.let {
            Switch(
                checked = it,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NeupTheme.colors.textOnPrimary,
                    checkedTrackColor = NeupTheme.colors.primaryDefault,
                    uncheckedThumbColor = NeupTheme.colors.borderInput,
                    uncheckedTrackColor = NeupTheme.colors.surfaceDefault,
                    uncheckedBorderColor = NeupTheme.colors.borderInput
                )
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun SettingsItemWebPreview() {
    NeupTheme {
        SettingsItem(
            title = "닉네임",
            onClick = {},
            value = "뜨개구리",
            isArrowVisible = true
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun SettingsItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        SettingsItem(
            title = "닉네임",
            onClick = {},
            value = "뜨개구리",
            isArrowVisible = true
        )
    }
}

@Preview(name = "제목만")
@Composable
private fun SettingsItemTitleOnlyPreview() {
    NeupTheme {
        SettingsItem(
            title = "로그아웃",
            onClick = {}
        )
    }
}

@Preview(name = "스위치")
@Composable
private fun SettingsItemSwitchPreview() {
    NeupTheme {
        SettingsItem(
            title = "이용 기록 모으기",
            onClick = {},
            value = "늪을 더 좋게 만드는 데 써요.",
            checked = true
        )
    }
}