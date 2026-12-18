package com.neup.presentation.ui.feed.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.theme.NeupTheme

@Composable
fun PostCategory.surfaceColor(): Color = when (this) {
    PostCategory.IDOL -> NeupTheme.colors.categoryIdolSurface
    PostCategory.CHARACTER -> NeupTheme.colors.categoryCharacterSurface
    PostCategory.HOBBY -> NeupTheme.colors.categoryHobbySurface
    PostCategory.GOODS -> NeupTheme.colors.categoryGoodsSurface
    PostCategory.UNKNOWN -> NeupTheme.colors.surfaceSubtle
}

@Composable
fun PostCategory.textColor(): Color = when (this) {
    PostCategory.IDOL -> NeupTheme.colors.categoryIdolText
    PostCategory.CHARACTER -> NeupTheme.colors.categoryCharacterText
    PostCategory.HOBBY -> NeupTheme.colors.categoryHobbyText
    PostCategory.GOODS -> NeupTheme.colors.categoryGoodsText
    PostCategory.UNKNOWN -> NeupTheme.colors.textMuted
}