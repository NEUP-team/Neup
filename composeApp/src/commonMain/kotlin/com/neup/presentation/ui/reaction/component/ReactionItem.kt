package com.neup.presentation.ui.reaction.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.reaction.model.ReactionKind
import com.neup.presentation.ui.reaction.model.ReactionUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.ic_menu_reaction
import com.neup.resources.reaction_comment
import com.neup.resources.reaction_comment_hidden
import com.neup.resources.reaction_comment_restored
import com.neup.resources.reaction_post_hidden
import com.neup.resources.reaction_post_restored
import com.neup.resources.reaction_thanks
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object ReactionItemDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val spacing = 12.dp
    val webNoticeIconBoxSize = 52.dp
    val phoneNoticeIconBoxSize = 44.dp
    val noticeIconSize = 22.dp
}

private const val CONTENT_MAX_LINES = 2

@Composable
fun ReactionItem(
    reaction: ReactionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val padding = if (isPhone) ReactionItemDimens.phonePadding else ReactionItemDimens.webPadding
    val backgroundColor = if (reaction.isRead) {
        NeupTheme.colors.surfaceDefault
    } else {
        NeupTheme.colors.primarySubtle
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(ReactionItemDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (reaction.kind) {
            ReactionKind.Thanks,
            is ReactionKind.Comment -> NeupAvatar(nickname = reaction.authorNickname)

            ReactionKind.PostHidden,
            ReactionKind.PostRestored,
            is ReactionKind.CommentHidden,
            is ReactionKind.CommentRestored -> ReactionNoticeIcon()
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reaction.titleText(),
                style = NeupTheme.typography.bodyLgBold
            )
            Text(
                text = reaction.contentText(),
                overflow = TextOverflow.Ellipsis,
                maxLines = CONTENT_MAX_LINES,
                style = NeupTheme.typography.bodyLgRegular
            )
            Text(
                text = formatRelativeTime(reaction.createdAt),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgRegular
            )
        }
    }
}

@Composable
private fun ReactionNoticeIcon(modifier: Modifier = Modifier) {
    val boxSize = if (NeupTheme.layoutType == NeupLayoutType.PHONE) {
        ReactionItemDimens.phoneNoticeIconBoxSize
    } else {
        ReactionItemDimens.webNoticeIconBoxSize
    }

    Box(
        modifier = modifier
            .size(boxSize)
            .clip(CircleShape)
            .background(NeupTheme.colors.surfaceSubtle),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_menu_reaction),
            contentDescription = null,
            modifier = Modifier.size(ReactionItemDimens.noticeIconSize),
            tint = NeupTheme.colors.textMuted
        )
    }
}

@Composable
private fun ReactionUiModel.titleText(): String = when (kind) {
    ReactionKind.Thanks -> stringResource(Res.string.reaction_thanks, authorNickname)
    is ReactionKind.Comment -> stringResource(Res.string.reaction_comment, authorNickname)
    ReactionKind.PostHidden -> stringResource(Res.string.reaction_post_hidden)
    ReactionKind.PostRestored -> stringResource(Res.string.reaction_post_restored)
    is ReactionKind.CommentHidden -> stringResource(Res.string.reaction_comment_hidden)
    is ReactionKind.CommentRestored -> stringResource(Res.string.reaction_comment_restored)
}

private fun ReactionUiModel.contentText(): String = when (kind) {
    ReactionKind.Thanks,
    ReactionKind.PostHidden,
    ReactionKind.PostRestored -> subjectName

    is ReactionKind.Comment -> kind.content

    is ReactionKind.CommentHidden -> kind.content

    is ReactionKind.CommentRestored -> kind.content
}

@Preview(name = "웹사이트")
@Composable
private fun ReactionItemWebPreview() {
    NeupTheme {
        ReactionItem(
            reaction = DummyData.dummyReactions.items.first(),
            onClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun ReactionItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        ReactionItem(
            reaction = DummyData.dummyReactions.items.first(),
            onClick = {}
        )
    }
}

@Preview(name = "읽음")
@Composable
private fun ReactionItemReadPreview() {
    NeupTheme {
        ReactionItem(
            reaction = DummyData.dummyReactions.items.last(),
            onClick = {}
        )
    }
}

@Preview(name = "댓글")
@Composable
private fun ReactionItemCommentPreview() {
    NeupTheme {
        ReactionItem(
            reaction = DummyData.dummyReactions.items[1],
            onClick = {}
        )
    }
}

@Preview(name = "글 숨겨짐")
@Composable
private fun ReactionItemPostHiddenPreview() {
    val reaction = DummyData.dummyReactions.items.first().copy(
        kind = ReactionKind.PostHidden
    )

    NeupTheme {
        ReactionItem(
            reaction = reaction,
            onClick = {}
        )
    }
}

@Preview(name = "글 되살아남")
@Composable
private fun ReactionItemPostRestoredPreview() {
    val reaction = DummyData.dummyReactions.items.first().copy(
        kind = ReactionKind.PostRestored
    )

    NeupTheme {
        ReactionItem(
            reaction = reaction,
            onClick = {}
        )
    }
}

@Preview(name = "댓글 숨겨짐")
@Composable
private fun ReactionItemCommentHiddenPreview() {
    val reaction = DummyData.dummyReactions.items.first().copy(
        kind = ReactionKind.CommentHidden(content = "필름은 어디서 사요?")
    )

    NeupTheme {
        ReactionItem(
            reaction = reaction,
            onClick = {}
        )
    }
}

@Preview(name = "댓글 되살아남")
@Composable
private fun ReactionItemCommentRestoredPreview() {
    val reaction = DummyData.dummyReactions.items.first().copy(
        kind = ReactionKind.CommentRestored(content = "필름은 어디서 사요?")
    )

    NeupTheme {
        ReactionItem(
            reaction = reaction,
            onClick = {}
        )
    }
}