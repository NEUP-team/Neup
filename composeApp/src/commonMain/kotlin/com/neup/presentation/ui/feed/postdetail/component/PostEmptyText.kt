package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.ui.theme.NeupTheme

@Composable
fun PostEmptyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = NeupTheme.colors.textMuted,
        style = NeupTheme.typography.bodyMdRegular
    )
}

@Preview
@Composable
private fun PostEmptyTextPreview() {
    NeupTheme {
        PostEmptyText(text = "아직 댓글이 없어요. 처음으로 남겨 보세요.")
    }
}