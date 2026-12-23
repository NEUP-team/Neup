package com.neup.presentation.ui.model

data class CursorPageUiModel<T>(
    val items: List<T>,
    val nextCursor: String?
) {
    val hasNext: Boolean
        get() = nextCursor != null
}

fun <T> CursorPageUiModel<T>.append(
    nextList: CursorPageUiModel<T>,
    idOf: (T) -> Long
): CursorPageUiModel<T> {
    val existingIds = items.map(idOf).toSet()
    val newItems = nextList.items.filter { item -> idOf(item) !in existingIds }

    return CursorPageUiModel(
        items = items + newItems,
        nextCursor = nextList.nextCursor
    )
}