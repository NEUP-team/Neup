package com.neup.presentation.link

import kotlinx.browser.window

private const val NEW_TAB_TARGET = "_blank"

internal class WebLinkOpener : LinkOpener {
    override fun open(url: String) {
        window.open(url = url, target = NEW_TAB_TARGET)
    }
}