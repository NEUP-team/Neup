package com.neup.presentation.ui.postwrite.model

import androidx.compose.foundation.text.input.TextFieldState

class PostWriteFormFieldState(guideCount: Int) {
    val subjectName = TextFieldState()
    val reason = TextFieldState()
    val guides = List(guideCount) { PostWriteGuideFieldState() }
    val nextStep = TextFieldState()

    fun toSummary(): PostWriteFormSummary =
        PostWriteFormSummary(
            subjectName = subjectName.text.toString().trim(),
            reason = reason.text.toString().trim(),
            guides = guides.map { guide -> guide.toSummary() },
            nextStep = nextStep.text.toString().trim()
        )
}