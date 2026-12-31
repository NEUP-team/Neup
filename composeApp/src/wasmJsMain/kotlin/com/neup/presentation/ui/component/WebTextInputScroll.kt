package com.neup.presentation.ui.component

import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop

private const val TOUCH_SLOP_PX = 8
private const val LONG_PRESS_MILLIS = 400

internal fun HTMLElement.passScrollToCanvas() {
    passScrollToCanvas(
        field = this,
        touchSlop = TOUCH_SLOP_PX,
        longPressMillis = LONG_PRESS_MILLIS
    )
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun passScrollToCanvas(
    field: HTMLElement,
    touchSlop: Int,
    longPressMillis: Int
): Unit = js(
    """{
        const scrollCanvas = (point, deltaX, deltaY, deltaMode) => {
            const canvas = [...document.querySelectorAll("compose-component div")]
                .find((element) => element.shadowRoot)
                ?.shadowRoot.querySelector("canvas");
            canvas?.dispatchEvent(new WheelEvent("wheel", {
                clientX: point.clientX,
                clientY: point.clientY,
                deltaX: deltaX,
                deltaY: deltaY,
                deltaMode: deltaMode,
                bubbles: true,
                cancelable: true
            }));
        };

        field.addEventListener("wheel", (event) => {
            event.preventDefault();
            scrollCanvas(event, event.deltaX, event.deltaY, event.deltaMode);
        }, { passive: false });

        let drag = null;
        field.addEventListener("touchstart", (event) => {
            const startY = event.touches[0].clientY;
            drag = event.touches.length === 1
                ? { startY: startY, lastY: startY, startedAt: Date.now(), isMoving: false }
                : null;
        }, { passive: true });
        field.addEventListener("touchmove", (event) => {
            if (!drag) return;

            const touch = event.touches[0];
            if (!drag.isMoving) {
                if (Date.now() - drag.startedAt > longPressMillis) {
                    drag = null;
                    return;
                }
                if (Math.abs(touch.clientY - drag.startY) < touchSlop) return;

                drag.isMoving = true;
            }
            event.preventDefault();
            scrollCanvas(touch, 0, drag.lastY - touch.clientY, 0);
            drag.lastY = touch.clientY;
        }, { passive: false });
    }"""
)