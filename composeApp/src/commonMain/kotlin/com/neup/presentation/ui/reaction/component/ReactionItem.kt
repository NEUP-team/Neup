package com.neup.presentation.ui.reaction.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.postTitleRes
import com.neup.presentation.ui.reaction.model.ReactionKind
import com.neup.presentation.ui.reaction.model.ReactionUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.reaction_comment
import com.neup.resources.reaction_comment_hidden
import com.neup.resources.reaction_comment_restored
import com.neup.resources.reaction_post_hidden
import com.neup.resources.reaction_post_restored
import com.neup.resources.reaction_thanks
import org.jetbrains.compose.resources.stringResource

private object ReactionItemDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val borderWidth = 1.dp
    val webPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val spacing = 12.dp
}

private const val COMMENT_MESSAGE_MAX_LINES = 1

@Composable
fun ReactionItem(
    reaction: ReactionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) ReactionItemDimens.phoneRadius else ReactionItemDimens.webRadius
    val shape = RoundedCornerShape(radius)
    val padding = if (isPhone) ReactionItemDimens.phonePadding else ReactionItemDimens.webPadding
    val messageStyle = if (isPhone) {
        NeupTheme.typography.bodySmRegular
    } else {
        NeupTheme.typography.bodyMdRegular
    }
    val timeStyle = if (isPhone) {
        NeupTheme.typography.captionMdRegular
    } else {
        NeupTheme.typography.captionLgRegular
    }
    val messageMaxLines = when (reaction.kind) {
        ReactionKind.Thanks,
        ReactionKind.PostHidden,
        ReactionKind.PostRestored -> Int.MAX_VALUE

        is ReactionKind.Comment,
        is ReactionKind.CommentHidden,
        is ReactionKind.CommentRestored -> COMMENT_MESSAGE_MAX_LINES
    }
    val backgroundColor = if (reaction.isRead) {
        NeupTheme.colors.surfaceDefault
    } else {
        NeupTheme.colors.primarySubtle
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = ReactionItemDimens.borderWidth,
                color = NeupTheme.colors.borderDefault,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(padding),
        horizontalArrangement = Arrangement.spacedBy(ReactionItemDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = reaction.messageText(),
            modifier = Modifier.weight(1f),
            overflow = TextOverflow.Ellipsis,
            maxLines = messageMaxLines,
            style = messageStyle
        )
        Text(
            text = formatRelativeTime(reaction.createdAt),
            color = NeupTheme.colors.textMuted,
            style = timeStyle
        )
    }
}

@Composable
private fun ReactionUiModel.messageText(): String = when (kind) {
    ReactionKind.Thanks -> {
        val titleRes = postTitleRes(subjectName)
        val postTitle = stringResource(titleRes, subjectName)
        stringResource(Res.string.reaction_thanks, authorNickname, postTitle)
    }

    is ReactionKind.Comment -> {
        stringResource(Res.string.reaction_comment, authorNickname, kind.content)
    }

    ReactionKind.PostHidden -> stringResource(Res.string.reaction_post_hidden, subjectName)

    ReactionKind.PostRestored -> stringResource(Res.string.reaction_post_restored, subjectName)

    is ReactionKind.CommentHidden -> {
        stringResource(Res.string.reaction_comment_hidden, kind.content)
    }

    is ReactionKind.CommentRestored -> {
        stringResource(Res.string.reaction_comment_restored, kind.content)
    }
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