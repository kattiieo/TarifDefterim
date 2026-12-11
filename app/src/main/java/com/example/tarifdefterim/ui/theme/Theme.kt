package com.example.tarifdefterim.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// Telefonun duvar kâğıdı renklerine göre değişmesin diye dinamik renk kapalı; her zaman fıstık yeşili.
private fun schemeFor(c: AppColors): ColorScheme {
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = c.pistachioDark,
        onPrimary = if (c.isDark) Color(0xFF15210E) else Color.White,
        primaryContainer = c.pistachio,
        onPrimaryContainer = c.ink,
        secondary = c.pistachioDeep,
        onSecondary = c.ink,
        secondaryContainer = c.pistachioLight,
        onSecondaryContainer = c.ink,
        tertiary = c.pistachioDark,
        background = c.paper,
        onBackground = c.ink,
        surface = c.paper,
        onSurface = c.ink,
        surfaceVariant = c.pistachioPale,
        onSurfaceVariant = c.inkSoft,
        surfaceContainerLowest = c.paper,
        surfaceContainerLow = c.pistachioPale,
        surfaceContainer = c.pistachioPale,
        surfaceContainerHigh = c.pistachioLight,
        surfaceContainerHighest = c.pistachioLight,
        outline = if (c.isDark) Color(0xFF5D6B53) else Color(0xFF9DB08A),
        outlineVariant = if (c.isDark) Color(0xFF34402E) else Color(0xFFD7E2CB),
    )
}

@Composable
fun TarifDefterimTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkAppColors else LightAppColors
    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(colorScheme = schemeFor(colors), typography = Typography) {
            // Renk verilmeyen yazılar da temaya uysun.
            CompositionLocalProvider(LocalContentColor provides colors.ink, content = content)
        }
    }
}
