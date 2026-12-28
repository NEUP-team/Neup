package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.PostShareResult
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsString
import kotlin.js.Promise

private const val POST_PATH = "/post"

internal class WebPostSharer : PostSharer {
    @OptIn(ExperimentalWasmJsInterop::class)
    override suspend fun share(postId: Long, subjectName: String): PostShareResult {
        val url = "${window.location.origin}$POST_PATH/$postId"
        val resultName = if (isShareSupported()) {
            openShareSheet(text = subjectName, url = url).await<JsString>()
        } else {
            copyLink(url).await<JsString>()
        }

        return PostShareResult.valueOf(resultName.toString())
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun isShareSupported(): Boolean = js("typeof navigator.share === 'function'")

@OptIn(ExperimentalWasmJsInterop::class)
private fun openShareSheet(text: String, url: String): Promise<JsString> = js(
    """navigator.share({ text: text, url: url }).then(
        () => 'SHARED',
        (error) => ['AbortError', 'InvalidStateError'].includes(error.name) ? 'CANCELED' : 'FAILED'
    )"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun copyLink(url: String): Promise<JsString> = js(
    """navigator.clipboard
        ? navigator.clipboard.writeText(url).then(() => 'LINK_COPIED', () => 'FAILED')
        : Promise.resolve('FAILED')"""
)