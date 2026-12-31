package com.neup.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.text.font.FontWeight
import com.neup.resources.Res
import com.neup.resources.app_name
import com.neup.resources.ibm_plex_sans_kr_bold
import com.neup.resources.ibm_plex_sans_kr_regular
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.preloadFont
import org.jetbrains.compose.resources.stringResource
import kotlin.js.ExperimentalWasmJsInterop

private const val FIRST_LOADING_ID = "first-loading"
private const val STARTED_ATTRIBUTE = "data-started"
private const val MAX_WAIT_MILLIS = 10_000
private const val FRAMES_UNTIL_DRAWN = 2

internal suspend fun preloadStrings() {
    getString(Res.string.app_name)
}

@OptIn(ExperimentalWasmJsInterop::class)
internal fun limitFirstLoading() {
    document.getElementById(FIRST_LOADING_ID)?.setAttribute(
        qualifiedName = STARTED_ATTRIBUTE,
        value = ""
    )
    window.setTimeout(
        handler = {
            removeFirstLoading()
            null
        },
        timeout = MAX_WAIT_MILLIS
    )
}

@Composable
internal fun FirstLoadingEffect() {
    val appName = stringResource(Res.string.app_name)
    val regularFont by preloadFont(
        resource = Res.font.ibm_plex_sans_kr_regular,
        weight = FontWeight.Normal
    )
    val boldFont by preloadFont(
        resource = Res.font.ibm_plex_sans_kr_bold,
        weight = FontWeight.Bold
    )

    val isReady = appName.isNotEmpty() && regularFont != null && boldFont != null

    LaunchedEffect(isReady) {
        if (!isReady) return@LaunchedEffect

        repeat(FRAMES_UNTIL_DRAWN) { withFrameNanos { } }
        removeFirstLoading()
    }
}

private fun removeFirstLoading() {
    document.getElementById(FIRST_LOADING_ID)?.remove()
}