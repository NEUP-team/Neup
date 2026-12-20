package com.neup.presentation.ui.postwrite.model

import com.neup.domain.feature.post.model.PostStarterBoard
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.util.withHttpsScheme

data class PostWriteStarterUiModel(
    val kind: PostStarterKind,
    val title: String = "",
    val url: String = "",
    val isErrorVisible: Boolean = false
) {
    internal val isComplete: Boolean
        get() = title.isNotBlank() && url.isNotBlank()

    internal val isIncomplete: Boolean
        get() = title.isBlank() != url.isBlank()
}

fun PostWriteStarterUiModel.toBoard(order: Int): PostStarterBoard =
    PostStarterBoard(
        order = order,
        kind = kind.name,
        title = title.trim(),
        url = url.trim().withHttpsScheme()
    )