package com.example.videocompressor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val BaseTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private fun compact(style: TextStyle) = style.copy(
    fontSize = style.fontSize * 0.93f,
    lineHeight = style.lineHeight * 0.95f
)

/** A compact scale applied consistently to every Material text role. */
val Typography = Typography(
    displayLarge = compact(BaseTypography.displayLarge),
    displayMedium = compact(BaseTypography.displayMedium),
    displaySmall = compact(BaseTypography.displaySmall),
    headlineLarge = compact(BaseTypography.headlineLarge),
    headlineMedium = compact(BaseTypography.headlineMedium),
    headlineSmall = compact(BaseTypography.headlineSmall),
    titleLarge = compact(BaseTypography.titleLarge),
    titleMedium = compact(BaseTypography.titleMedium),
    titleSmall = compact(BaseTypography.titleSmall),
    bodyLarge = compact(BaseTypography.bodyLarge),
    bodyMedium = compact(BaseTypography.bodyMedium),
    bodySmall = compact(BaseTypography.bodySmall),
    labelLarge = compact(BaseTypography.labelLarge),
    labelMedium = compact(BaseTypography.labelMedium),
    labelSmall = compact(BaseTypography.labelSmall)
)
