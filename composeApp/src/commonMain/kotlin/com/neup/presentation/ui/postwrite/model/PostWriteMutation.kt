package com.neup.presentation.ui.postwrite.model

internal sealed interface PostWriteMutation {

    sealed interface RequestFinished : PostWriteMutation

    data object RequestFailed : RequestFinished

    data class PostLoaded(
        val draft: PostWriteDraftUiModel,
        val form: PostWriteFormSummary
    ) : PostWriteMutation

    data object PostNotFound : PostWriteMutation

    data object PostLoadFailed : PostWriteMutation

    data class FormEdited(val form: PostWriteFormSummary) : PostWriteMutation
}