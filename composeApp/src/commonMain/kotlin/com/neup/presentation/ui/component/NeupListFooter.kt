package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.list_more
import org.jetbrains.compose.resources.stringResource

private object NeupListFooterDimens {
    val minHeight = 44.dp
    val indicatorSize = 24.dp
    val indicatorStrokeWidth = 2.dp
}

@Composable
fun NeupListFooter(
    isLoading: Boolean,
    onLoadMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NeupListFooterDimens.minHeight),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(NeupListFooterDimens.indicatorSize),
                color = NeupTheme.colors.primaryDefault,
                strokeWidth = NeupListFooterDimens.indicatorStrokeWidth
            )
        } else {
            NeupButton(
                text = stringResource(Res.string.list_more),
                onClick = onLoadMoreClick,
                color = NeupButtonColor.SECONDARY
            )
        }
    }
}

@Preview
@Composable
private fun NeupListFooterPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NeupListFooter(
                isLoading = false,
                onLoadMoreClick = {}
            )
            NeupListFooter(
                isLoading = true,
                onLoadMoreClick = {}
            )
        }
    }
}