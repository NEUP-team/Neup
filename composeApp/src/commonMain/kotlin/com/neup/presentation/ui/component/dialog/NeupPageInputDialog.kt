package com.neup.presentation.ui.component.dialog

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
import com.neup.presentation.ui.component.NeupFullScreenOverlay
import com.neup.presentation.ui.component.NeupPageBarDefaults
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.page_input_dismiss
import com.neup.resources.page_input_placeholder
import com.neup.resources.page_input_submit
import com.neup.resources.page_input_title
import org.jetbrains.compose.resources.stringResource

private object NeupPageInputDialogDimens {
    val maxWidth = 400.dp
    val radius = 18.dp
    val padding = 24.dp
    val spacing = 16.dp
    val buttonSpacing = 8.dp
}

@Composable
fun NeupPageInputDialog(
    totalPages: Int,
    inputFieldState: TextFieldState,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(NeupPageInputDialogDimens.radius)

    Dialog(onDismissRequest = onDismiss) {
        NeupFullScreenOverlay {
            Column(
                modifier = modifier
                    .widthIn(max = NeupPageInputDialogDimens.maxWidth)
                    .background(color = NeupTheme.colors.surfaceDefault, shape = shape)
                    .padding(NeupPageInputDialogDimens.padding),
                verticalArrangement = Arrangement.spacedBy(NeupPageInputDialogDimens.spacing)
            ) {
                Text(
                    text = stringResource(Res.string.page_input_title),
                    color = NeupTheme.colors.textDefault,
                    style = NeupTheme.typography.headingSmExtraBold
                )

                NeupTextField(
                    state = inputFieldState,
                    placeholder = stringResource(
                        Res.string.page_input_placeholder,
                        formatCount(totalPages)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLength = NeupPageBarDefaults.INPUT_MAX_LENGTH,
                    isDigitsOnly = true,
                    onSubmit = onSubmit
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        NeupPageInputDialogDimens.buttonSpacing
                    )
                ) {
                    NeupButton(
                        text = stringResource(Res.string.page_input_dismiss),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        color = NeupButtonColor.SUBTLE
                    )
                    NeupButton(
                        text = stringResource(Res.string.page_input_submit),
                        onClick = onSubmit,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NeupPageInputDialogPreview() {
    NeupTheme {
        NeupPageInputDialog(
            totalPages = 12,
            inputFieldState = rememberTextFieldState(),
            onDismiss = {},
            onSubmit = {}
        )
    }
}