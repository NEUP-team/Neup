package com.neup.presentation.ui.mypage.settings.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
    val spacing = 12.dp
    val iconSize = 24.dp
}

@Composable
fun SettingsItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null
) {
    val padding = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        SettingsItemDimens.phonePadding
    } else {
        SettingsItemDimens.webPadding
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(padding),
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

        Icon(
            painter = painterResource(Res.drawable.ic_chevron_right),
            contentDescription = null,
            modifier = Modifier.size(SettingsItemDimens.iconSize),
            tint = NeupTheme.colors.textMuted
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun SettingsItemWebPreview() {
    NeupTheme {
        SettingsItem(
            title = "닉네임",
            onClick = {},
            value = "뜨개구리"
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
            value = "뜨개구리"
        )
    }
}

@Preview(name = "값 없음")
@Composable
private fun SettingsItemEmptyPreview() {
    NeupTheme {
        SettingsItem(
            title = "닉네임",
            onClick = {}
        )
    }
}