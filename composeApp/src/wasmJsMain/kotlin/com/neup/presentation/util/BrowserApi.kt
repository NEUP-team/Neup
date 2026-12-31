package com.neup.presentation.util

import org.w3c.dom.HTMLElement

private const val BEHIND_CANVAS_Z_INDEX = "-1"
private const val IN_FRONT_OF_CANVAS_Z_INDEX = ""

internal fun HTMLElement.placeBehindCanvas() {
    setContainerZIndex(BEHIND_CANVAS_Z_INDEX)
}

internal fun HTMLElement.placeInFrontOfCanvas() {
    setContainerZIndex(IN_FRONT_OF_CANVAS_Z_INDEX)
}

private fun HTMLElement.setContainerZIndex(zIndex: String) {
    (parentElement as? HTMLElement)?.style?.zIndex = zIndex
}