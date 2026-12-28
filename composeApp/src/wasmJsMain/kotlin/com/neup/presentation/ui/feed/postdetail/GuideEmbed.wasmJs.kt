package com.neup.presentation.ui.feed.postdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.HtmlElementView
import com.neup.presentation.util.placeBehindCanvas
import com.neup.presentation.util.placeInFrontOfCanvas
import kotlinx.browser.document
import org.w3c.dom.HTMLIFrameElement
import org.w3c.dom.HTMLImageElement
import kotlin.js.ExperimentalWasmJsInterop

private const val VIDEO_ORIGIN = "https://www.youtube.com"
private const val VIDEO_PAUSE_MESSAGE =
    """{"event":"command","func":"pauseVideo","args":""}"""
private const val VIDEO_ALLOW =
    "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"

@Composable
actual fun GuideVideoEmbed(
    embedUrl: String,
    isDialogVisible: Boolean,
    modifier: Modifier
) {
    HtmlElementView(
        factory = {
            val iframe = document.createElement("iframe") as HTMLIFrameElement
            iframe.src = embedUrl
            iframe.setAttribute("allow", VIDEO_ALLOW)
            iframe.setAttribute("allowfullscreen", "")
            iframe.setAttribute("referrerpolicy", "strict-origin-when-cross-origin")
            iframe.style.setProperty("border", "0")
            iframe.style.setProperty("width", "100%")
            iframe.style.setProperty("height", "100%")
            iframe
        },
        modifier = modifier.drawBehind {
            drawRect(color = Color.Transparent, blendMode = BlendMode.Clear)
        },
        update = { iframe ->
            if (isDialogVisible) {
                iframe.pauseVideo()
                iframe.placeBehindCanvas()
            } else {
                iframe.placeInFrontOfCanvas()
            }
        }
    )
}

@Composable
actual fun GuidePhotoEmbed(
    url: String,
    description: String,
    modifier: Modifier
) {
    HtmlElementView(
        factory = {
            val image = document.createElement("img") as HTMLImageElement
            image.src = url
            image.alt = description
            image.style.setProperty("width", "100%")
            image.style.setProperty("height", "100%")
            image.style.setProperty("object-fit", "contain")
            image
        },
        modifier = modifier.drawBehind {
            drawRect(color = Color.Transparent, blendMode = BlendMode.Clear)
        },
        update = { image -> image.placeBehindCanvas() }
    )
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun HTMLIFrameElement.pauseVideo() {
    contentWindow?.postMessage(VIDEO_PAUSE_MESSAGE.toJsString(), VIDEO_ORIGIN)
}