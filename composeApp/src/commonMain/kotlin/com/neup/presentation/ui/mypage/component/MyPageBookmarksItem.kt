package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_bookmark
import com.neup.resources.my_page_bookmarks_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object MyPageBookmarksItemDimens {
    val minHeight = 60.dp
    val spacing = 8.dp
    val iconSize = 24.dp
}

@Composable
fun MyPageBookmarksItem(
    bookmarkCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        HorizontalDivider(color = NeupTheme.colors.borderDefault)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
                .heightIn(min = MyPageBookmarksItemDimens.minHeight),
            horizontalArrangement = Arrangement.spacedBy(MyPageBookmarksItemDimens.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_bookmark),
                contentDescription = null,
                modifier = Modifier.size(MyPageBookmarksItemDimens.iconSize),
                tint = NeupTheme.colors.textMuted
            )
            Text(
                text = stringResource(Res.string.my_page_bookmarks_title),
                modifier = Modifier.weight(1f),
                style = NeupTheme.typography.bodyLgRegular
            )

            MyPageCountLabel(count = bookmarkCount)
        }

        HorizontalDivider(color = NeupTheme.colors.borderDefault)
    }
}

@Preview
@Composable
private fun MyPageBookmarksItemPreview() {
    NeupTheme {
        MyPageBookmarksItem(
            bookmarkCount = 8,
            onClick = {}
        )
    }
}