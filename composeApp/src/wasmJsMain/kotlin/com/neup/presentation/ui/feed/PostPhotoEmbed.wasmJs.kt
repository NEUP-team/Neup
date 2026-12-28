package com.neup.presentation.ui.feed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.HtmlElementView
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement

private const val BEHIND_CANVAS_Z_INDEX = "-1"

@Composable
actual fun PostPhotoEmbed(
    url: String,
    description: String,
    onLoadFail: () -> Unit,
    modifier: Modifier
) {
    var isLoaded by remember(url) { mutableStateOf(false) }

    val currentOnLoadFail by rememberUpdatedState(onLoadFail)

    key(url) {
        // 사진이 창을 가리거나 스크롤을 막지 않게 캔버스 뒤에 두고 그 자리만 투명하게 지움
        HtmlElementView(
            factory = {
                val image = document.createElement("img") as HTMLImageElement
                image.addEventListener("load", { isLoaded = true })
                image.addEventListener("error", { currentOnLoadFail() })
                image.setAttribute("referrerpolicy", "no-referrer")
                image.alt = description
                image.style.setProperty("object-fit", "cover")
                image.src = url
                image
            },
            modifier = modifier.drawBehind {
                if (isLoaded) drawRect(color = Color.Transparent, blendMode = BlendMode.Clear)
            },
            update = { image -> image.placeBehindCanvas() }
        )
    }
}

private fun HTMLImageElement.placeBehindCanvas() {
    (parentElement as? HTMLElement)?.style?.zIndex = BEHIND_CANVAS_Z_INDEX
}