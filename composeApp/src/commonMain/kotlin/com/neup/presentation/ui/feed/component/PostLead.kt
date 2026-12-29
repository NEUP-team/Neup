package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.model.PostMediaType
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.firstSentence

private object PostLeadDimens {
    val barWidth = 3.dp
    val spacing = 14.dp
}

private const val CARD_MAX_LINES = 4

@Composable
fun PostLead(
    reason: String,
    modifier: Modifier = Modifier,
    type: PostMediaType = PostMediaType.WIDE
) {
    val maxLines = if (type == PostMediaType.CARD) CARD_MAX_LINES else Int.MAX_VALUE

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PostLeadDimens.spacing)
    ) {
        Box(
            modifier = Modifier
                .width(PostLeadDimens.barWidth)
                .fillMaxHeight()
                .background(NeupTheme.colors.primaryDefault)
        )

        Text(
            text = reason.firstSentence(),
            overflow = TextOverflow.Ellipsis,
            maxLines = maxLines,
            style = type.textStyle()
        )
    }
}

@Composable
private fun PostMediaType.textStyle(): TextStyle {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE

    return when (this) {
        PostMediaType.WIDE -> {
            if (isPhone) {
                NeupTheme.typography.headingSmExtraBold
            } else {
                NeupTheme.typography.headingLgExtraBold
            }
        }

        PostMediaType.CARD -> {
            if (isPhone) {
                NeupTheme.typography.bodyLgBold
            } else {
                NeupTheme.typography.headingSmExtraBold
            }
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostLeadWebPreview() {
    NeupTheme {
        PostLead(reason = DummyData.dummyPosts.first().reason)
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostLeadPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostLead(reason = DummyData.dummyPosts.first().reason)
    }
}

@Preview(name = "카드")
@Composable
private fun PostLeadCardPreview() {
    NeupTheme {
        PostLead(
            reason = DummyData.dummyPosts.first().reason,
            type = PostMediaType.CARD
        )
    }
}