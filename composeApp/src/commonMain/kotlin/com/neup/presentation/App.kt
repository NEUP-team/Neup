package com.neup.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.app_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layoutType = NeupLayoutType.from(maxWidth)

        NeupTheme(layoutType = layoutType) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NeupTheme.colors.surfaceDefault),
                contentAlignment = Alignment.Center
            ) {
                Text(text = stringResource(Res.string.app_name))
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