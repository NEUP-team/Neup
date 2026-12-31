package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.KeyboardEvent
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.math.ceil

private const val INPUT_CLASS = "neup-text-input"
private const val ENTER_KEY = "Enter"
private const val IME_KEY_CODE = 229
private const val FONT_FAMILY = "NeupTextInput"
private const val REGULAR_FONT_URL =
    "/composeResources/com.neup.resources/font/ibm_plex_sans_kr_regular.ttf"
private const val BOLD_FONT_URL =
    "/composeResources/com.neup.resources/font/ibm_plex_sans_kr_bold.ttf"
private val baseStyles = mapOf(
    "display" to "block",
    "width" to "100%",
    "height" to "100%",
    "box-sizing" to "border-box",
    "margin" to "0",
    "border" to "0",
    "border-radius" to "0",
    "outline" to "0",
    "resize" to "none",
    "overflow" to "hidden",
    "opacity" to "1",
    "-webkit-appearance" to "none",
    "word-break" to "normal",
    "overflow-wrap" to "anywhere"
)

internal class WebTextInput(
    private val isSingleLine: Boolean,
    private val maxLength: Int?,
    private val isDigitsOnly: Boolean,
    private val onTextChange: (String) -> Unit
) {
    val element: HTMLElement =
        document.createElement(if (isSingleLine) "input" else "textarea") as HTMLElement

    var contentHeight by mutableIntStateOf(0)
        private set

    private var isComposing = false
    private var isSubmitPending = false
    private var onSubmit: (() -> Unit)? = null

    init {
        element.className = INPUT_CLASS
        element.setAttribute("autocomplete", "off")
        element.setAttribute("autocapitalize", "off")
        element.setAttribute("spellcheck", "false")
        maxLength?.let { element.setAttribute("maxlength", it.toString()) }
        if (isDigitsOnly) element.setAttribute("inputmode", "numeric")
        baseStyles.forEach { (name, value) -> element.style.setProperty(name, value) }

        element.addEventListener("input", { handleInput() })
        element.addEventListener("compositionstart", { isComposing = true })
        element.addEventListener("compositionend", {
            isComposing = false
            handleInput()
        })
        if (isSingleLine) {
            element.addEventListener("keydown", { event -> handleKeyDown(event as KeyboardEvent) })
            element.addEventListener("keyup", { event -> handleKeyUp(event as KeyboardEvent) })
        }
        element.passScrollToCanvas()
        loadFonts(
            family = FONT_FAMILY,
            regularUrl = REGULAR_FONT_URL,
            boldUrl = BOLD_FONT_URL,
            onLoad = { measure() }
        )
    }

    fun setText(text: String) {
        if (isComposing || readText(element) == text) return

        writeText(field = element, text = text, caret = text.length)
        measure()
    }

    fun setEnabled(isEnabled: Boolean) {
        if (isEnabled) element.removeAttribute("disabled") else element.setAttribute("disabled", "")
    }

    fun blur() {
        element.blur()
    }

    fun setSubmit(imeAction: ImeAction, onSubmit: (() -> Unit)?) {
        this.onSubmit = onSubmit

        val hint = when {
            onSubmit == null -> "enter"
            imeAction == ImeAction.Search -> "search"
            else -> "go"
        }
        element.setAttribute("enterkeyhint", hint)
    }

    fun applyStyle(
        textStyle: TextStyle,
        caretColor: Color,
        backgroundColor: Color,
        contentPadding: PaddingValues
    ) {
        val textColor = textStyle.color.toCss()
        val letterSpacing = textStyle.letterSpacing
        val styles = mapOf(
            "padding" to contentPadding.toCss(),
            "background-color" to backgroundColor.toCss(),
            "color" to textColor,
            "-webkit-text-fill-color" to textColor,
            "caret-color" to caretColor.toCss(),
            "font-family" to FONT_FAMILY,
            "font-size" to "${textStyle.fontSize.value}px",
            "font-weight" to (textStyle.fontWeight ?: FontWeight.Normal).weight.toString(),
            "line-height" to textStyle.lineHeight.value.toString(),
            "letter-spacing" to if (letterSpacing.isEm) "${letterSpacing.value}em" else "normal"
        )
        styles.forEach { (name, value) -> element.style.setProperty(name, value) }
        measure()
    }

    fun measure() {
        if (!isSingleLine) contentHeight = readContentHeight(element)
    }

    private fun handleInput() {
        val text = readText(element)
        val allowedText = text.toAllowedInput(maxLength = maxLength, isDigitsOnly = isDigitsOnly)
        if (!isComposing && allowedText != text) {
            val textBeforeCaret = text.take(readCaret(element))
            val allowedTextBeforeCaret =
                textBeforeCaret.toAllowedInput(maxLength = maxLength, isDigitsOnly = isDigitsOnly)
            writeText(field = element, text = allowedText, caret = allowedTextBeforeCaret.length)
        }

        onTextChange(allowedText)
        measure()
    }

    private fun handleKeyDown(event: KeyboardEvent) {
        isSubmitPending = false
        if (!event.isEnter()) return

        // 조합을 끝내는 Enter는 브라우저마다 한 번이나 두 번 와서, 손을 뗄 때까지 미룬다
        if (event.isComposing || event.keyCode == IME_KEY_CODE) {
            isSubmitPending = true
            return
        }

        event.preventDefault()
        if (!event.repeat) onSubmit?.invoke()
    }

    private fun handleKeyUp(event: KeyboardEvent) {
        if (!isSubmitPending || !event.isEnter()) return

        isSubmitPending = false
        onSubmit?.invoke()
    }
}

internal fun TextStyle.minHeight(minLines: Int, contentPadding: PaddingValues): Dp {
    val textHeight = ceil(fontSize.value * lineHeight.value * minLines).dp
    val topPadding = contentPadding.calculateTopPadding()
    val bottomPadding = contentPadding.calculateBottomPadding()
    return textHeight + topPadding + bottomPadding
}

private fun KeyboardEvent.isEnter(): Boolean = key == ENTER_KEY || code == ENTER_KEY

private fun PaddingValues.toCss(): String {
    val sides = listOf(
        calculateTopPadding(),
        calculateRightPadding(LayoutDirection.Ltr),
        calculateBottomPadding(),
        calculateLeftPadding(LayoutDirection.Ltr)
    )
    return sides.joinToString(" ") { side -> "${side.value}px" }
}

private fun Color.toCss(): String {
    if (alpha == 0f) return "transparent"

    val rgb = toArgb() and 0xFFFFFF
    return "#${rgb.toString(16).padStart(length = 6, padChar = '0')}"
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun readText(field: HTMLElement): String = js("field.value")

@OptIn(ExperimentalWasmJsInterop::class)
private fun readCaret(field: HTMLElement): Int = js("field.selectionStart")

@OptIn(ExperimentalWasmJsInterop::class)
private fun writeText(field: HTMLElement, text: String, caret: Int): Unit = js(
    """{
        field.value = text;
        if (field.getRootNode().activeElement === field) field.setSelectionRange(caret, caret);
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun readContentHeight(field: HTMLElement): Int = js(
    """{
        const height = field.style.height;
        field.style.height = "0px";
        const contentHeight = field.scrollHeight;
        field.style.height = height;
        return contentHeight;
    }"""
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun loadFonts(
    family: String,
    regularUrl: String,
    boldUrl: String,
    onLoad: () -> Unit
): Unit = js(
    """{
        if (!window.neupTextInputFonts) {
            const load = (url, weight) => {
                const font = new FontFace(family, "url(" + url + ")", { weight: weight });
                document.fonts.add(font);
                return font.load();
            };
            window.neupTextInputFonts = Promise.allSettled([
                load(regularUrl, "400"),
                load(boldUrl, "700")
            ]);
        }
        window.neupTextInputFonts.then(() => onLoad());
    }"""
)