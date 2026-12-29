package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.feed_welcome_close
import com.neup.resources.feed_welcome_hide_today
import com.neup.resources.feed_welcome_message
import com.neup.resources.feed_welcome_title
import com.neup.resources.ic_heart
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object FeedWelcomeBarDimens {
    val dividerThickness = 1.dp
    val webHorizontalPadding = 24.dp
    val webVerticalPadding = 12.dp
    val phoneHorizontalPadding = 16.dp
    val phoneTopPadding = 12.dp
    val iconSize = 24.dp
    val iconSpacing = 12.dp
    val actionSpacing = 20.dp
    val actionMinHeight = 44.dp
}

@Composable
fun FeedWelcomeBar(
    onHideTodayClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = FeedWelcomeBarDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )

        when (NeupTheme.layoutType) {
            NeupLayoutType.PHONE -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = FeedWelcomeBarDimens.phoneHorizontalPadding,
                            top = FeedWelcomeBarDimens.phoneTopPadding,
                            end = FeedWelcomeBarDimens.phoneHorizontalPadding
                        )
                ) {
                    FeedWelcomeMessage()

                    FeedWelcomeActions(
                        onHideTodayClick = onHideTodayClick,
                        onCloseClick = onCloseClick,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            NeupLayoutType.WEB -> {
                Row(
                    modifier = Modifier.padding(
                        horizontal = FeedWelcomeBarDimens.webHorizontalPadding,
                        vertical = FeedWelcomeBarDimens.webVerticalPadding
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FeedWelcomeMessage(modifier = Modifier.weight(1f))

                    FeedWelcomeActions(
                        onHideTodayClick = onHideTodayClick,
                        onCloseClick = onCloseClick
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedWelcomeMessage(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(FeedWelcomeBarDimens.iconSpacing)
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_heart),
            contentDescription = null,
            modifier = Modifier.size(FeedWelcomeBarDimens.iconSize),
            tint = NeupTheme.colors.primaryDefault
        )

        Column {
            Text(
                text = stringResource(Res.string.feed_welcome_title),
                color = NeupTheme.colors.textDefault,
                style = NeupTheme.typography.bodyLgBold
            )
            Text(
                text = stringResource(Res.string.feed_welcome_message),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodyMdRegular
            )
        }
    }
}

@Composable
private fun FeedWelcomeActions(
    onHideTodayClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(FeedWelcomeBarDimens.actionSpacing)
    ) {
        FeedWelcomeAction(
            text = stringResource(Res.string.feed_welcome_hide_today),
            onClick = onHideTodayClick
        )
        FeedWelcomeAction(
            text = stringResource(Res.string.feed_welcome_close),
            onClick = onCloseClick
        )
    }
}

@Composable
private fun FeedWelcomeAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = FeedWelcomeBarDimens.actionMinHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodyMdRegular
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun FeedWelcomeBarWebPreview() {
    NeupTheme {
        FeedWelcomeBar(
            onHideTodayClick = {},
            onCloseClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedWelcomeBarPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        FeedWelcomeBar(
            onHideTodayClick = {},
            onCloseClick = {}
        )
    }
}