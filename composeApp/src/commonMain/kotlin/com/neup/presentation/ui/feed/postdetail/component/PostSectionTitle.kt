package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object PostSectionTitleDimens {
    val bottomPadding = 12.dp
}

@Composable
fun PostSectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier.padding(bottom = PostSectionTitleDimens.bottomPadding),
        color = NeupTheme.colors.textMuted,
        style = NeupTheme.typography.bodySmBold
    )
}

@Preview
@Composable
private fun PostSectionTitlePreview() {
    NeupTheme {
        PostSectionTitle(text = "빠진 이유")
    }
}