package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.feed_page_input_dismiss
import com.neup.resources.feed_page_input_placeholder
import com.neup.resources.feed_page_input_submit
import com.neup.resources.feed_page_input_title
import org.jetbrains.compose.resources.stringResource

private object FeedPageInputDialogDimens {
    val maxWidth = 400.dp
    val radius = 16.dp
    val padding = 24.dp
    val spacing = 16.dp
    val buttonSpacing = 8.dp
}

@Composable
fun FeedPageInputDialog(
    totalPages: Int,
    inputFieldState: TextFieldState,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(FeedPageInputDialogDimens.radius)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .widthIn(max = FeedPageInputDialogDimens.maxWidth)
                .background(color = NeupTheme.colors.surfaceDefault, shape = shape)
                .padding(FeedPageInputDialogDimens.padding),
            verticalArrangement = Arrangement.spacedBy(FeedPageInputDialogDimens.spacing)
        ) {
            Text(
                text = stringResource(Res.string.feed_page_input_title),
                color = NeupTheme.colors.textDefault,
                style = NeupTheme.typography.headingSmExtraBold
            )

            NeupTextField(
                state = inputFieldState,
                placeholder = stringResource(
                    Res.string.feed_page_input_placeholder,
                    formatCount(totalPages)
                ),
                modifier = Modifier.fillMaxWidth(),
                maxLength = FeedUiState.PAGE_INPUT_MAX_LENGTH,
                isDigitsOnly = true,
                onKeyboardAction = { onSubmit() }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    FeedPageInputDialogDimens.buttonSpacing
                )
            ) {
                NeupButton(
                    text = stringResource(Res.string.feed_page_input_dismiss),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    color = NeupButtonColor.SECONDARY
                )
                NeupButton(
                    text = stringResource(Res.string.feed_page_input_submit),
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FeedPageInputDialogPreview() {
    NeupTheme {
        FeedPageInputDialog(
            totalPages = 12,
            inputFieldState = rememberTextFieldState(),
            onDismiss = {},
            onSubmit = {}
        )
    }
}