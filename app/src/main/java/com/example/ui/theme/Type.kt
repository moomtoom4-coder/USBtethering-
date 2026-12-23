package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val KhmerFontFamily = FontFamily(Font(R.font.noto_sans_khmer, FontWeight.Normal))

val DisplayFontFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))

val MonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

fun appTypography(isKhmer: Boolean): Typography {
  val bodyFamily = if (isKhmer) KhmerFontFamily else DisplayFontFamily
  val titleFamily = if (isKhmer) KhmerFontFamily else DisplayFontFamily
  return Typography(
    displaySmall =
      TextStyle(
        fontFamily = titleFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = if (isKhmer) 44.sp else 36.sp,
        letterSpacing = if (isKhmer) 0.sp else (-0.5).sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = titleFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = if (isKhmer) 36.sp else 30.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = titleFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = if (isKhmer) 30.sp else 26.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = titleFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = if (isKhmer) 26.sp else 22.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = if (isKhmer) 22.sp else 20.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = if (isKhmer) 25.sp else 22.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = if (isKhmer) 22.sp else 19.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = if (isKhmer) 19.sp else 16.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = if (isKhmer) 22.sp else 18.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = if (isKhmer) 18.sp else 16.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = if (isKhmer) 16.sp else 14.sp,
      ),
  )
}
