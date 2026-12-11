package com.example.tarifdefterim.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Uygulamanın kendi renkleri; açık ve koyu tema için ayrı ayrı. */
data class AppColors(
    val isDark: Boolean,
    val paper: Color,          // sayfa zemini
    val ink: Color,            // ana yazı
    val inkSoft: Color,        // ikincil yazı
    val pistachioPale: Color,  // hafif kutular, alanlar
    val pistachioLight: Color, // kartlar
    val pistachio: Color,      // büyük daire, düğmeler
    val pistachioDeep: Color,  // + düğmeleri
    val pistachioDark: Color,  // vurgu yazıları
    val skyLight: Color,       // su kutusu, şişe gövdesi
    val sky: Color,            // su
    val skyDeep: Color,        // şişe kapağı
    val aqua: Color,           // içecekler kutusu
    val aquaDeep: Color,
    val lavender: Color,       // atıştırmalık kutusu
    val lavenderDeep: Color,
    val butter: Color,         // kahvaltı kutusu
    val butterDeep: Color,
    val peach: Color,          // akşam kutusu
    val peachDeep: Color,
)

val LightAppColors = AppColors(
    isDark = false,
    paper = Color(0xFFFFFFFF),
    ink = Color(0xFF1F2A1B),
    inkSoft = Color(0xFF5C6656),
    pistachioPale = Color(0xFFEEF5E1),
    pistachioLight = Color(0xFFD3E6B5),
    pistachio = Color(0xFFB4D48A),
    pistachioDeep = Color(0xFF93C572),
    pistachioDark = Color(0xFF4E7A2C),
    skyLight = Color(0xFFDDEBFA),
    sky = Color(0xFF9CC8F2),
    skyDeep = Color(0xFF3F84D4),
    aqua = Color(0xFFD5F0EB),
    aquaDeep = Color(0xFF6CC3B5),
    lavender = Color(0xFFE3DAF7),
    lavenderDeep = Color(0xFFA48BE0),
    butter = Color(0xFFFBEBC0),
    butterDeep = Color(0xFFF2C14E),
    peach = Color(0xFFF9DACB),
    peachDeep = Color(0xFFE8916B),
)

val DarkAppColors = AppColors(
    isDark = true,
    paper = Color(0xFF131911),
    ink = Color(0xFFE6EDDD),
    inkSoft = Color(0xFFA5B09C),
    pistachioPale = Color(0xFF1D2619),
    pistachioLight = Color(0xFF283622),
    pistachio = Color(0xFF557A36),
    pistachioDeep = Color(0xFF6E9C4B),
    pistachioDark = Color(0xFFADD884),
    skyLight = Color(0xFF1A2836),
    sky = Color(0xFF2F6596),
    skyDeep = Color(0xFF6FA8E8),
    aqua = Color(0xFF172E2B),
    aquaDeep = Color(0xFF4FA597),
    lavender = Color(0xFF252036),
    lavenderDeep = Color(0xFF8670C4),
    butter = Color(0xFF332C1A),
    butterDeep = Color(0xFFC59E3C),
    peach = Color(0xFF35231C),
    peachDeep = Color(0xFFC97652),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

// Ekranlarda kısa adlarla kullanılır; o anki temanın rengini verir.
val Paper: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.paper
val Ink: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.ink
val InkSoft: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.inkSoft
val PistachioPale: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.pistachioPale
val PistachioLight: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.pistachioLight
val Pistachio: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.pistachio
val PistachioDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.pistachioDeep
val PistachioDark: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.pistachioDark
val SkyLight: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.skyLight
val Sky: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.sky
val SkyDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.skyDeep
val Aqua: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.aqua
val AquaDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.aquaDeep
val Lavender: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.lavender
val LavenderDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.lavenderDeep
val Butter: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.butter
val ButterDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.butterDeep
val Peach: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.peach
val PeachDeep: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.peachDeep
