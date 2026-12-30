package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAppealGuide
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.appeal_message
import com.neup.resources.post_detail_hidden_notice
import com.neup.resources.post_hidden_badge
import org.jetbrains.compose.resources.stringResource

private object PostHiddenNoticeDimens {
    val radius = 14.dp
    val padding = 16.dp
    val spacing = 8.dp
}

@Composable
fun PostHiddenNotice(
    onContactCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(PostHiddenNoticeDimens.radius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = NeupTheme.colors.surfaceSubtle, shape = shape)
            .padding(PostHiddenNoticeDimens.padding),
        verticalArrangement = Arrangement.spacedBy(PostHiddenNoticeDimens.spacing)
    ) {
        Text(
            text = stringResource(Res.string.post_hidden_badge),
            color = NeupTheme.colors.textDefault,
            style = NeupTheme.typography.bodyMdBold
        )
        Text(
            text = stringResource(Res.string.post_detail_hidden_notice),
            color = NeupTheme.colors.textSubtle,
            style = NeupTheme.typography.bodyMdRegular
        )

        NeupAppealGuide(
            message = stringResource(Res.string.appeal_message),
            onCopyClick = onContactCopyClick
        )
    }
}

@Preview
@Composable
private fun PostHiddenNoticePreview() {
    NeupTheme {
        PostHiddenNotice(onContactCopyClick = {})
    }
}