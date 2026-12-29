package com.neup.presentation.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private const val SHIMMER_DURATION_MILLIS = 1600
private const val SHIMMER_ALPHA = 0.6f

@Composable
fun Modifier.neupShimmer(): Modifier {
    val lightColor = NeupTheme.colors.surfaceDefault.copy(alpha = SHIMMER_ALPHA)
    val edgeColor = lightColor.copy(alpha = 0f)

    val transition = rememberInfiniteTransition()
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = LinearEasing)
        )
    )

    return drawWithContent {
        drawContent()

        val startX = size.width * (progress * 2 - 1)
        val endX = startX + size.width
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(edgeColor, lightColor, edgeColor),
                startX = startX,
                endX = endX
            )
        )
    }
}

@Preview
@Composable
private fun NeupShimmerPreview() {
    NeupTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .neupShimmer()
                .background(NeupTheme.colors.surfaceSubtle)
        )
    }
}