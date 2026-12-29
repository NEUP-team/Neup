package com.neup.presentation.ui.search.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.component.PostLead
import com.neup.presentation.ui.feed.component.PostPhoto
import com.neup.presentation.ui.feed.model.PostMediaType
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.afterFirstSentence
import com.neup.resources.Res
import com.neup.resources.post_author_favorite
import org.jetbrains.compose.resources.stringResource

private object SearchPostCardDimens {
    val authorTopPadding = 8.dp
    val reasonTopPadding = 4.dp
}

private const val LEAD_ASPECT_RATIO = 4f / 3f
private const val SUBJECT_NAME_MAX_LINES = 2
private const val REASON_MAX_LINES = 2

@Composable
fun SearchPostCard(
    post: PostUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPhotoFailed by rememberSaveable(post.photoUrl) { mutableStateOf(false) }

    val photoUrl = post.photoUrl.takeUnless { isPhotoFailed }
    val bodyReason = if (photoUrl != null) post.reason else post.reason.afterFirstSentence()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = null, onClick = onClick)
    ) {
        if (photoUrl != null) {
            PostPhoto(
                url = photoUrl,
                description = post.subjectName,
                onLoadFail = { isPhotoFailed = true },
                type = PostMediaType.CARD
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(LEAD_ASPECT_RATIO)
            ) {
                PostLead(
                    reason = post.reason,
                    type = PostMediaType.CARD
                )
            }
        }

        Text(
            text = stringResource(Res.string.post_author_favorite, post.authorNickname),
            modifier = Modifier.padding(top = SearchPostCardDimens.authorTopPadding),
            color = NeupTheme.colors.textMuted,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = NeupTheme.typography.bodySmRegular
        )
        Text(
            text = post.subjectName,
            overflow = TextOverflow.Ellipsis,
            maxLines = SUBJECT_NAME_MAX_LINES,
            style = NeupTheme.typography.bodyXlBold
        )
        if (bodyReason.isNotEmpty()) {
            Text(
                text = bodyReason,
                modifier = Modifier.padding(top = SearchPostCardDimens.reasonTopPadding),
                overflow = TextOverflow.Ellipsis,
                maxLines = REASON_MAX_LINES,
                style = NeupTheme.typography.bodySmRegular
            )
        }
    }
}

@Preview(name = "웹사이트, 사진 있음")
@Composable
private fun SearchPostCardPhotoPreview() {
    NeupTheme {
        SearchPostCard(
            post = DummyData.dummyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "웹사이트, 사진 없음")
@Composable
private fun SearchPostCardLeadWebPreview() {
    NeupTheme {
        SearchPostCard(
            post = DummyData.dummyPosts.last(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰, 사진 없음")
@Composable
private fun SearchPostCardLeadPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        SearchPostCard(
            post = DummyData.dummyPosts.last(),
            onClick = {}
        )
    }
}