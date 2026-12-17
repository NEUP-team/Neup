package com.neup.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.navigation.AppNavigation
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layoutType = NeupLayoutType.from(maxWidth)

        NeupTheme(layoutType = layoutType) {
            AppNavigation(modifier = Modifier.fillMaxSize())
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