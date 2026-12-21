package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.background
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
import com.neup.presentation.ui.feed.component.surfaceColor
import com.neup.presentation.ui.feed.component.textColor
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.hasFinalConsonant
import com.neup.resources.Res
import com.neup.resources.post_detail_author
import com.neup.resources.post_title_eul
import com.neup.resources.post_title_reul
import org.jetbrains.compose.resources.stringResource

private object MyBookmarkCardDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val titleTopPadding = 4.dp
    val authorTopPadding = 8.dp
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
    val categoryStyle = if (isPhone) {
        NeupTheme.typography.captionMdExtraBold
    } else {
        NeupTheme.typography.captionLgExtraBold
    }
    val titleStyle = if (isPhone) {
        NeupTheme.typography.bodyLgBold
    } else {
        NeupTheme.typography.bodyXlBold
    }
    val authorStyle = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }
    val categoryLabelRes = bookmark.category.labelRes()
    val titleRes = if (bookmark.subjectName.hasFinalConsonant()) {
        Res.string.post_title_eul
    } else {
        Res.string.post_title_reul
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
            .background(bookmark.category.surfaceColor())
            .clickable(onClick = onClick)
            .padding(padding)
    ) {
        categoryLabelRes?.let {
            Text(
                text = stringResource(it),
                color = bookmark.category.textColor(),
                style = categoryStyle
            )
        }
        Text(
            text = stringResource(titleRes, bookmark.subjectName),
            modifier = Modifier.padding(top = MyBookmarkCardDimens.titleTopPadding),
            style = titleStyle
        )
        Text(
            text = stringResource(Res.string.post_detail_author, bookmark.authorNickname),
            modifier = Modifier.padding(top = MyBookmarkCardDimens.authorTopPadding),
            color = NeupTheme.colors.textSubtle,
            style = authorStyle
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

@Preview(name = "모르는 종류")
@Composable
private fun MyBookmarkCardUnknownPreview() {
    NeupTheme {
        MyBookmarkCard(
            bookmark = DummyData.dummyMyBookmarks.first().copy(category = PostCategory.UNKNOWN),
            onClick = {}
        )
    }
}