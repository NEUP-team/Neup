package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private object NeupSnackbarDimens {
    val margin = 16.dp
    val radius = 12.dp
}

class NeupSnackbarController(
    private val hostState: SnackbarHostState,
    private val scope: CoroutineScope
) {
    fun show(message: String) {
        scope.launch {
            hostState.currentSnackbarData?.dismiss()
            hostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }
}

val LocalNeupSnackbar = staticCompositionLocalOf<NeupSnackbarController> {
    error("LocalNeupSnackbar is not provided")
}

@Composable
fun rememberNeupSnackbarController(hostState: SnackbarHostState): NeupSnackbarController {
    val scope = rememberCoroutineScope()

    return remember(hostState, scope) { NeupSnackbarController(hostState, scope) }
}

@Composable
fun NeupSnackbar(
    message: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(NeupSnackbarDimens.radius)

    Snackbar(
        modifier = modifier.padding(NeupSnackbarDimens.margin),
        shape = shape,
        containerColor = NeupTheme.colors.surfaceInverse,
        contentColor = NeupTheme.colors.textInverse
    ) {
        Text(
            text = message,
            style = NeupTheme.typography.bodySmRegular
        )
    }
}

@Preview
@Composable
private fun NeupSnackbarPreview() {
    NeupTheme {
        NeupSnackbar(message = "소개 글을 불러오지 못했어요. 다시 시도해 주세요.")
    }
}