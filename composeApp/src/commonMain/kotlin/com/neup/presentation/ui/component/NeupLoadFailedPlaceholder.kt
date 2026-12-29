package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.load_failed_message
import com.neup.resources.load_failed_title
import org.jetbrains.compose.resources.stringResource

private object NeupLoadFailedPlaceholderDimens {
    val verticalPadding = 64.dp
    val spacing = 8.dp
}

@Composable
fun NeupLoadFailedPlaceholder(
    modifier: Modifier = Modifier,
    message: String = stringResource(Res.string.load_failed_message)
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = NeupLoadFailedPlaceholderDimens.verticalPadding),
        verticalArrangement = Arrangement.spacedBy(NeupLoadFailedPlaceholderDimens.spacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.load_failed_title),
            textAlign = TextAlign.Center,
            style = NeupTheme.typography.headingSmExtraBold
        )
        Text(
            text = message,
            color = NeupTheme.colors.textMuted,
            textAlign = TextAlign.Center,
            style = NeupTheme.typography.bodySmRegular
        )
    }
}

@Preview
@Composable
private fun NeupLoadFailedPlaceholderPreview() {
    NeupTheme {
        NeupLoadFailedPlaceholder()
    }
}