package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_author_favorite
import org.jetbrains.compose.resources.stringResource

private object PostTitleDimens {
    val spacing = 12.dp
    val labelSpacing = 2.dp
}

@Composable
fun PostTitle(
    authorNickname: String,
    subjectName: String,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val titleStyle = if (isPhone) {
        NeupTheme.typography.headingMdExtraBold
    } else {
        NeupTheme.typography.headingLgExtraBold
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PostTitleDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DisableSelection { NeupAvatar(nickname = authorNickname) }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PostTitleDimens.labelSpacing)
        ) {
            Text(
                text = stringResource(Res.string.post_author_favorite, authorNickname),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )
            Text(
                text = subjectName,
                style = titleStyle
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostTitleWebPreview() {
    NeupTheme {
        PostTitle(
            authorNickname = "도토리",
            subjectName = "코바늘 뜨개질"
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostTitlePhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostTitle(
            authorNickname = "도토리",
            subjectName = "코바늘 뜨개질"
        )
    }
}