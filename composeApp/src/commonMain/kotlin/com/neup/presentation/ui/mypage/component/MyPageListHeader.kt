package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_detail_related_posts_more
import org.jetbrains.compose.resources.stringResource

private object MyPageListHeaderDimens {
    val minHeight = 44.dp
    val viewAllStartPadding = 16.dp
}

@Composable
fun MyPageListHeader(
    title: String,
    isViewAllVisible: Boolean,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textStyle = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        NeupTheme.typography.captionLgExtraBold
    } else {
        NeupTheme.typography.bodySmExtraBold
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MyPageListHeaderDimens.minHeight),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = NeupTheme.colors.textMuted,
            style = textStyle
        )

        if (isViewAllVisible) {
            Box(
                modifier = Modifier
                    .heightIn(min = MyPageListHeaderDimens.minHeight)
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = onViewAllClick
                    )
                    .padding(start = MyPageListHeaderDimens.viewAllStartPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.post_detail_related_posts_more),
                    style = textStyle
                )
            }
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageListHeaderWebPreview() {
    NeupTheme {
        MyPageListHeader(
            title = "내가 소개한 것",
            isViewAllVisible = true,
            onViewAllClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageListHeaderPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageListHeader(
            title = "내가 소개한 것",
            isViewAllVisible = true,
            onViewAllClick = {}
        )
    }
}

@Preview(name = "더보기 없음")
@Composable
private fun MyPageListHeaderNoViewAllPreview() {
    NeupTheme {
        MyPageListHeader(
            title = "내가 소개한 것",
            isViewAllVisible = false,
            onViewAllClick = {}
        )
    }
}