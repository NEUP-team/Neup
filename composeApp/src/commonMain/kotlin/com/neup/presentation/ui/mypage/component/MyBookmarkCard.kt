package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_author_favorite
import org.jetbrains.compose.resources.stringResource

private object MyBookmarkCardDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val titleTopPadding = 4.dp
}

@Composable
fun MyBookmarkCard(
    bookmark: MyBookmarkUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) MyBookmarkCardDimens.phoneRadius else MyBookmarkCardDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val padding = if (isPhone) {
        MyBookmarkCardDimens.phonePadding
    } else {
        MyBookmarkCardDimens.webPadding
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = MyBookmarkCardDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(padding)
    ) {
        Text(
            text = stringResource(Res.string.post_author_favorite, bookmark.authorNickname),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
        Text(
            text = bookmark.subjectName,
            modifier = Modifier.padding(top = MyBookmarkCardDimens.titleTopPadding),
            style = NeupTheme.typography.bodyXlBold
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyBookmarkCardWebPreview() {
    NeupTheme {
        MyBookmarkCard(
            bookmark = DummyData.dummyMyBookmarks.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyBookmarkCardPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyBookmarkCard(
            bookmark = DummyData.dummyMyBookmarks.first(),
            onClick = {}
        )
    }
}