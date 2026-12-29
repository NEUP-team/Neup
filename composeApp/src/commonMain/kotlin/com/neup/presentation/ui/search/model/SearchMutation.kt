package com.neup.presentation.ui.search.model

import com.neup.presentation.ui.feed.model.PostPageUiModel

internal sealed interface SearchMutation {

    data class PostsLoaded(val postPage: PostPageUiModel) : SearchMutation

    data object PostsLoadFailed : SearchMutation

    data object PageLoadFailed : SearchMutation

    data class KeywordInputEdited(val isFilled: Boolean) : SearchMutation

    data class SearchStarted(val keyword: String) : SearchMutation
}