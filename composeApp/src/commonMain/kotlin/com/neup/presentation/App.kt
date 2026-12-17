package com.neup.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.navigation.AppNavigation
import com.neup.presentation.ui.component.LocalNeupSnackbar
import com.neup.presentation.ui.component.rememberNeupSnackbarController
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarController = rememberNeupSnackbarController(snackbarHostState)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layoutType = NeupLayoutType.from(maxWidth)

        NeupTheme(layoutType = layoutType) {
            CompositionLocalProvider(LocalNeupSnackbar provides snackbarController) {
                AppNavigation(
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    NeupTheme {
        App()
    }
}