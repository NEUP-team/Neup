package com.neup.presentation.ui.postwrite.model

import androidx.compose.foundation.text.input.TextFieldState
import com.neup.domain.feature.post.model.PostStarterBoard
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.util.withHttpsScheme

class PostWriteStarterFieldState {
    val title = TextFieldState()
    val url = TextFieldState()

    fun toSummary(): PostWriteStarterSummary =
        PostWriteStarterSummary(
            title = title.text.toString().trim(),
            url = url.text.toString().trim()
        )
}

fun PostWriteStarterFieldState.toBoard(order: Int, kind: PostStarterKind): PostStarterBoard =
    PostStarterBoard(
        order = order,
        kind = kind.name,
        title = title.text.toString().trim(),
        url = url.text.toString().trim().withHttpsScheme()
    )