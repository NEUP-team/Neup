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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object NeupAvatarDimens {
    val webSize = 52.dp
    val phoneSize = 44.dp
    val smallSize = 36.dp
}

enum class NeupAvatarSize {
    MEDIUM,
    SMALL
}

@Composable
fun NeupAvatar(
    nickname: String,
    modifier: Modifier = Modifier,
    size: NeupAvatarSize = NeupAvatarSize.MEDIUM
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val avatarSize = avatarSize(isPhone = isPhone, size = size)
    val textStyle = avatarTextStyle(isPhone = isPhone, size = size)
    val avatarColors = NeupTheme.colors.avatars
    val avatarColor = avatarColors[nickname.sumOf { it.code } % avatarColors.size]

    Box(
        modifier = modifier
            .size(avatarSize)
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

private fun avatarSize(isPhone: Boolean, size: NeupAvatarSize): Dp = when {
    size == NeupAvatarSize.SMALL -> NeupAvatarDimens.smallSize
    isPhone -> NeupAvatarDimens.phoneSize
    else -> NeupAvatarDimens.webSize
}

@Composable
private fun avatarTextStyle(isPhone: Boolean, size: NeupAvatarSize): TextStyle = when {
    size == NeupAvatarSize.SMALL -> NeupTheme.typography.bodySmBold
    isPhone -> NeupTheme.typography.bodyXlBold
    else -> NeupTheme.typography.headingSmExtraBold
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

@Preview(name = "작게")
@Composable
private fun NeupAvatarSmallPreview() {
    NeupTheme {
        NeupAvatar(
            nickname = "모카",
            size = NeupAvatarSize.SMALL
        )
    }
}