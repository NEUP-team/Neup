package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object NeupEmptyPlaceholderDimens {
    val verticalPadding = 32.dp
    val spacing = 12.dp
}

@Composable
fun NeupEmptyPlaceholder(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = NeupEmptyPlaceholderDimens.verticalPadding),
        verticalArrangement = Arrangement.spacedBy(NeupEmptyPlaceholderDimens.spacing)
    ) {
        Text(
            text = message,
            style = NeupTheme.typography.bodyMdRegular
        )

        if (actionText != null) {
            NeupButton(
                text = actionText,
                onClick = onActionClick,
                color = NeupButtonColor.SECONDARY
            )
        }
    }
}

@Preview(name = "버튼 있음")
@Composable
private fun NeupEmptyPlaceholderPreview() {
    NeupTheme {
        NeupEmptyPlaceholder(
            message = "이 조건에 맞는 소개 글이 아직 없어요.",
            actionText = "조건 지우기",
            onActionClick = {}
        )
    }
}

@Preview(name = "버튼 없음")
@Composable
private fun NeupEmptyPlaceholderNoActionPreview() {
    NeupTheme {
        NeupEmptyPlaceholder(message = "아직 소개한 최애가 없어요.")
    }
}