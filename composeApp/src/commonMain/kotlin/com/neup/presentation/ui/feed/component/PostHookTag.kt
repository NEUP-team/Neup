package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object PostHookTagDimens {
    val radius = 13.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp)
    val phonePadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
}

@Composable
fun PostHookTag(
    label: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val shape = RoundedCornerShape(PostHookTagDimens.radius)
    val padding = if (isPhone) {
        PostHookTagDimens.phonePadding
    } else {
        PostHookTagDimens.webPadding
    }
    val style = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }

    Text(
        text = label,
        modifier = modifier
            .border(
                width = PostHookTagDimens.borderWidth,
                color = NeupTheme.colors.borderTag,
                shape = shape
            )
            .padding(padding),
        color = NeupTheme.colors.textSubtle,
        style = style
    )
}

@Preview(name = "웹사이트")
@Composable
private fun PostHookTagWebPreview() {
    NeupTheme {
        PostHookTag(label = "성장 서사")
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostHookTagPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostHookTag(label = "성장 서사")
    }
}