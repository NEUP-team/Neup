package com.neup.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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
    val bodyXlRegular: TextStyle,
    val bodyXlBold: TextStyle,
    val bodyLgRegular: TextStyle,
    val bodyLgBold: TextStyle,
    val bodyMdRegular: TextStyle,
    val bodyMdBold: TextStyle,
    val bodyMdExtraBold: TextStyle,
    val bodySmRegular: TextStyle,
    val bodySmMedium: TextStyle,
    val bodySmBold: TextStyle,
    val bodySmExtraBold: TextStyle,
    val captionLgRegular: TextStyle,
    val captionLgBold: TextStyle,
    val captionLgExtraBold: TextStyle,
    val captionMdRegular: TextStyle,
    val captionMdBold: TextStyle,
    val captionMdExtraBold: TextStyle
)

private object NeupTypographyDimens {
    val headingLineHeight = 1.3.em
    val bodyLineHeight = 1.5.em
    val headingLargeLetterSpacing = (-0.03).em
    val headingSmallLetterSpacing = (-0.02).em
}

internal fun neupTypography(fontFamily: FontFamily) = NeupTypography(
    displayXlExtraBold = TextStyle(
        fontSize = 72.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingXlExtraBold = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingLgExtraBold = TextStyle(
        fontSize = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        letterSpacing = NeupTypographyDimens.headingLargeLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingMdExtraBold = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        letterSpacing = NeupTypographyDimens.headingSmallLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    headingSmExtraBold = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        letterSpacing = NeupTypographyDimens.headingSmallLetterSpacing,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    bodyXlRegular = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyXlBold = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    bodyLgRegular = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyLgBold = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.headingLineHeight
    ),
    bodyMdRegular = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyMdBold = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodyMdExtraBold = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodySmRegular = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodySmMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodySmBold = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    bodySmExtraBold = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionLgRegular = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionLgBold = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionLgExtraBold = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionMdRegular = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionMdBold = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    ),
    captionMdExtraBold = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = fontFamily,
        lineHeight = NeupTypographyDimens.bodyLineHeight
    )
)

internal val LocalNeupTypography = staticCompositionLocalOf {
    neupTypography(FontFamily.Default)
}