package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object PostWriteFieldLabelDimens {
    val spacing = 12.dp
}

@Composable
fun PostWriteFieldLabel(
    label: String,
    modifier: Modifier = Modifier,
    countText: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PostWriteFieldLabelDimens.spacing)
    ) {
        Text(
            text = label,
            modifier = Modifier
                .weight(1f)
                .alignByBaseline(),
            style = NeupTheme.typography.bodyLgBold
        )
        countText?.let {
            Text(
                text = it,
                modifier = Modifier.alignByBaseline(),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgRegular
            )
        }
    }
}

@Preview(name = "제목만")
@Composable
private fun PostWriteFieldLabelPreview() {
    NeupTheme {
        PostWriteFieldLabel(label = "어떤 종류인가요")
    }
}

@Preview(name = "글자 수")
@Composable
private fun PostWriteFieldLabelCountPreview() {
    NeupTheme {
        PostWriteFieldLabel(
            label = "이래서 빠졌어요",
            countText = "12 / 200자"
        )
    }
}