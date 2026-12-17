package com.neup.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class NeupTypography(
    val displayXlExtraBold: TextStyle,
    val headingXlExtraBold: TextStyle,
    val headingLgExtraBold: TextStyle,
    val headingMdExtraBold: TextStyle,
    val headingSmExtraBold: TextStyle,
    val bodyLgRegular: TextStyle,
    val bodyMdBold: TextStyle,
    val bodyMdExtraBold: TextStyle,
    val bodySmRegular: TextStyle,
    val captionMdBold: TextStyle
)

private object NeupTypographyDimens {
    val headingLineHeight = 1.3.em
    val bodyLineHeight = 1.5.em
    val headingLargeLetterSpacing = (-0.03).em
    val headingSmallLetterSpacing = (-0.02).em
}

internal val DefaultNeupTypography = NeupTypography(
    displayXlExtraBold = TextStyle(
        fontSize = 72.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingXlExtraBold = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingLgExtraBold = TextStyle(
        fontSize = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingMdExtraBold = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = NeupTypographyDimens.headingSmallLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingSmExtraBold = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = NeupTypographyDimens.headingSmallLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    bodyLgRegular = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyMdBold = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyMdExtraBold = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodySmRegular = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionMdBold = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    )
)

internal val LocalNeupTypography = staticCompositionLocalOf { DefaultNeupTypography }