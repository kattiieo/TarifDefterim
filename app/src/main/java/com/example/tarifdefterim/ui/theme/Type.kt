package com.example.tarifdefterim.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Başlıklar tırnaklı (serif), metinler ince ve sade — örnek tasarımdaki gibi.
private val Headline = FontFamily.Serif
private val Body = FontFamily.SansSerif

val Typography = Typography(
    displaySmall = TextStyle(fontFamily = Headline, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 46.sp),
    headlineMedium = TextStyle(fontFamily = Headline, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = Headline, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Headline, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.Light, fontSize = 17.sp, lineHeight = 25.sp, letterSpacing = 0.3.sp),
    bodyMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Light, fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.2.sp),
    labelLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = 0.3.sp),
)
