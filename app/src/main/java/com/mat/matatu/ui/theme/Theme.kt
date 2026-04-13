package com.mat.matatu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── MaT Color Palette (Bolt-inspired: dark bg, bold green accent) ───
val MaTGreen        = Color(0xFF34D186)   // Primary accent (Bolt-like green)
val MaTGreenDark    = Color(0xFF1FA866)
val MaTDarkBg       = Color(0xFF0F0F0F)   // Main background
val MaTSurface      = Color(0xFF1A1A1A)   // Cards / surfaces
val MaTSurface2     = Color(0xFF232323)   // Elevated cards
val MaTBorder       = Color(0xFF2E2E2E)
val MaTTextPrimary  = Color(0xFFFFFFFF)
val MaTTextSecondary= Color(0xFFAAAAAA)
val MaTRed          = Color(0xFFFF4C4C)
val MaTAmber        = Color(0xFFFFA726)
val MaTBlue         = Color(0xFF3D9BFF)

private val DarkColorScheme = darkColorScheme(
    primary          = MaTGreen,
    onPrimary        = Color(0xFF003319),
    primaryContainer = MaTGreenDark,
    secondary        = MaTBlue,
    background       = MaTDarkBg,
    surface          = MaTSurface,
    onBackground     = MaTTextPrimary,
    onSurface        = MaTTextPrimary,
    outline          = MaTBorder,
    error            = MaTRed,
)

private val LightColorScheme = lightColorScheme(
    primary          = Color(0xFF1A9E5C),
    onPrimary        = Color.White,
    secondary        = Color(0xFF1565C0),
    background       = Color(0xFFF5F5F5),
    surface          = Color.White,
    onBackground     = Color(0xFF1A1A1A),
    onSurface        = Color(0xFF1A1A1A),
    outline          = Color(0xFFE0E0E0),
    error            = Color(0xFFD32F2F),
)

@Composable
fun MaTabuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography   = Typography(),
        content      = content
    )
}