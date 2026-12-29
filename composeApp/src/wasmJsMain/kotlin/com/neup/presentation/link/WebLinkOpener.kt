package com.neup.presentation.link

import kotlinx.browser.window

private const val NEW_TAB_TARGET = "_blank"
private const val NO_OPENER_FEATURE = "noopener"

internal class WebLinkOpener : LinkOpener {
    override fun open(url: String) {
        window.open(url = url, target = NEW_TAB_TARGET, features = NO_OPENER_FEATURE)
    }
}