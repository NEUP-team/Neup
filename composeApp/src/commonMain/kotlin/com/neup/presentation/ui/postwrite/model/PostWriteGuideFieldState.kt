package com.neup.presentation.ui.postwrite.model

import androidx.compose.foundation.text.input.TextFieldState
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.util.withHttpsScheme

class PostWriteGuideFieldState {
    val title = TextFieldState()
    val url = TextFieldState()

    fun toSummary(): PostWriteGuideSummary =
        PostWriteGuideSummary(
            title = title.text.toString().trim(),
            url = url.text.toString().trim()
        )
}

fun PostWriteGuideFieldState.toBoard(order: Int, format: PostGuideFormat): PostGuideBoard =
    PostGuideBoard(
        order = order,
        kind = format.name,
        title = title.text.toString().trim(),
        url = url.text.toString().trim().withHttpsScheme()
    )