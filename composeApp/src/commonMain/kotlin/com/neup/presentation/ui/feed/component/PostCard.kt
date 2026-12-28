package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.afterFirstSentence
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.post_thanks_count
import org.jetbrains.compose.resources.stringResource

private object PostCardDimens {
    val dividerThickness = 1.dp
    val webTopPadding = 36.dp
    val phoneTopPadding = 26.dp
    val webColumnSpacing = 52.dp
    val webItemSpacing = 16.dp
    val phoneItemSpacing = 14.dp
}

private const val LEAD_COLUMN_WEIGHT = 5f
private const val BODY_COLUMN_WEIGHT = 4f

@Composable
fun PostCard(
    post: PostUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actionContent: @Composable () -> Unit = {}
) {
    var isPhotoFailed by rememberSaveable(post.photoUrl) { mutableStateOf(false) }

    val photoUrl = post.photoUrl.takeUnless { isPhotoFailed }
    val bodyReason = if (photoUrl != null) post.reason else post.reason.afterFirstSentence()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = null, onClick = onClick)
    ) {
        HorizontalDivider(
            thickness = PostCardDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )

        if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
            Column(
                modifier = Modifier.padding(top = PostCardDimens.phoneTopPadding),
                verticalArrangement = Arrangement.spacedBy(PostCardDimens.phoneItemSpacing)
            ) {
                PostTitle(
                    authorNickname = post.authorNickname,
                    subjectName = post.subjectName
                )

                PostCardLead(
                    post = post,
                    photoUrl = photoUrl,
                    onPhotoLoadFail = { isPhotoFailed = true }
                )

                PostCardBody(
                    post = post,
                    reason = bodyReason,
                    actionContent = actionContent
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(top = PostCardDimens.webTopPadding),
                horizontalArrangement = Arrangement.spacedBy(PostCardDimens.webColumnSpacing)
            ) {
                PostCardLead(
                    post = post,
                    photoUrl = photoUrl,
                    onPhotoLoadFail = { isPhotoFailed = true },
                    modifier = Modifier.weight(LEAD_COLUMN_WEIGHT)
                )

                Column(
                    modifier = Modifier.weight(BODY_COLUMN_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(PostCardDimens.webItemSpacing)
                ) {
                    PostTitle(
                        authorNickname = post.authorNickname,
                        subjectName = post.subjectName
                    )

                    PostCardBody(
                        post = post,
                        reason = bodyReason,
                        actionContent = actionContent
                    )
                }
            }
        }
    }
}

@Composable
private fun PostCardLead(
    post: PostUiModel,
    photoUrl: String?,
    onPhotoLoadFail: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (photoUrl != null) {
        PostPhoto(
            url = photoUrl,
            description = post.subjectName,
            onLoadFail = onPhotoLoadFail,
            modifier = modifier
        )
    } else {
        PostLead(
            reason = post.reason,
            modifier = modifier
        )
    }
}

@Composable
private fun PostCardBody(
    post: PostUiModel,
    reason: String,
    modifier: Modifier = Modifier,
    actionContent: @Composable () -> Unit
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val itemSpacing = if (isPhone) {
        PostCardDimens.phoneItemSpacing
    } else {
        PostCardDimens.webItemSpacing
    }
    val thanksCountText = formatCount(post.thanksCount)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        PostReason(
            reason = reason,
            hooks = post.hooks
        )

        Text(
            text = stringResource(Res.string.post_thanks_count, thanksCountText),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )

        actionContent()
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostCardWebPreview() {
    NeupTheme {
        PostCard(
            post = DummyData.dummyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostCardPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostCard(
            post = DummyData.dummyPosts.first(),
            onClick = {}
        )
    }
}

@Preview(name = "사진 없음")
@Composable
private fun PostCardNoPhotoPreview() {
    NeupTheme {
        PostCard(
            post = DummyData.dummyPosts.first().copy(photoUrl = null),
            onClick = {}
        )
    }
}

@Preview(name = "모르는 종류·빠지는 포인트")
@Composable
private fun PostCardUnknownPreview() {
    NeupTheme {
        PostCard(
            post = DummyData.dummyPosts.first().copy(
                category = PostCategory.UNKNOWN,
                hooks = listOf(PostHook.UNKNOWN, PostHook.COMFORT)
            ),
            onClick = {}
        )
    }
}