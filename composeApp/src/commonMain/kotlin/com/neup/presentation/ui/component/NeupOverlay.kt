package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

class NeupOverlay(
    val level: Int,
    bounds: Rect
) {
    var bounds by mutableStateOf(bounds)
        private set

    fun moveTo(newBounds: Rect) {
        bounds = newBounds
    }
}

class NeupOverlayState {
    private val overlays = mutableStateListOf<NeupOverlay>()

    fun show(overlay: NeupOverlay) {
        overlays.add(overlay)
    }

    fun hide(overlay: NeupOverlay) {
        overlays.remove(overlay)
    }

    fun isCovering(bounds: Rect, level: Int): Boolean =
        overlays.any { overlay -> overlay.level > level && overlay.bounds.overlaps(bounds) }
}

val LocalNeupOverlayState = staticCompositionLocalOf { NeupOverlayState() }

val LocalNeupOverlayLevel = staticCompositionLocalOf { 0 }

@Composable
fun NeupFullScreenOverlay(content: @Composable () -> Unit) {
    val level = LocalNeupOverlayLevel.current + 1

    val overlay = remember(level) {
        val fullScreenBounds = Rect(
            left = Float.NEGATIVE_INFINITY,
            top = Float.NEGATIVE_INFINITY,
            right = Float.POSITIVE_INFINITY,
            bottom = Float.POSITIVE_INFINITY
        )
        NeupOverlay(level = level, bounds = fullScreenBounds)
    }

    NeupOverlayEffect(overlay)

    CompositionLocalProvider(LocalNeupOverlayLevel provides level) {
        content()
    }
}

@Composable
fun NeupPartialOverlay(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val level = LocalNeupOverlayLevel.current + 1

    val overlay = remember(level) { NeupOverlay(level = level, bounds = Rect.Zero) }

    NeupOverlayEffect(overlay)

    Box(
        modifier = modifier.onGloballyPositioned { coordinates ->
            overlay.moveTo(coordinates.boundsInWindow())
        }
    ) {
        content()
    }
}

@Composable
private fun NeupOverlayEffect(overlay: NeupOverlay) {
    val overlayState = LocalNeupOverlayState.current

    DisposableEffect(overlayState, overlay) {
        overlayState.show(overlay)
        onDispose { overlayState.hide(overlay) }
    }
}