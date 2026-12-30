package com.neup.presentation.link

import com.neup.presentation.util.copyToClipboard

internal class WebTextCopier : TextCopier {
    override suspend fun copy(text: String): Boolean = copyToClipboard(text)
}