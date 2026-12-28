package com.neup.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object NeupAvatarDimens {
    val webSize = 52.dp
    val phoneSize = 44.dp
}

@Composable
fun NeupAvatar(
    nickname: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val size = if (isPhone) NeupAvatarDimens.phoneSize else NeupAvatarDimens.webSize
    val textStyle = if (isPhone) {
        NeupTheme.typography.bodyXlBold
    } else {
        NeupTheme.typography.headingSmExtraBold
    }
    val avatarColors = NeupTheme.colors.avatars
    val avatarColor = avatarColors[nickname.sumOf { it.code } % avatarColors.size]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColor.surface)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nickname.take(1),
            color = avatarColor.text,
            style = textStyle
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun NeupAvatarWebPreview() {
    NeupTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeupAvatar(nickname = "모카")
            NeupAvatar(nickname = "서리")
            NeupAvatar(nickname = "도토리")
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupAvatarPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupAvatar(nickname = "모카")
    }
}