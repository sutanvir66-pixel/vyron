package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VyronGlassPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassFill: Color,
    val glassFillElevated: Color,
    val glassBorder: Color,
    val glassSpecular: Color,
    val shadowColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentMagenta: Color,
    val accentMagentaDeep: Color,
    val accentGold: Color,
)

val LocalVyronGlass = staticCompositionLocalOf {
    VyronGlassPalette(
        isDark = false,
        bgTop = VyronBlushLight,
        bgMid = VyronBlushMid,
        bgBottom = VyronBlushEnd,
        glassFill = Color.White.copy(alpha = 0.74f),
        glassFillElevated = Color.White.copy(alpha = 0.88f),
        glassBorder = Color.White.copy(alpha = 0.90f),
        glassSpecular = Color.White.copy(alpha = 0.65f),
        shadowColor = VyronMagenta.copy(alpha = 0.14f),
        textPrimary = Color(0xFF1F101B),
        textSecondary = Color(0xFF6B4C5E),
        accentMagenta = VyronMagenta,
        accentMagentaDeep = VyronMagentaDeep,
        accentGold = VyronGold,
    )
}

private val LightGlassPalette = VyronGlassPalette(
    isDark = false,
    bgTop = VyronBlushLight,
    bgMid = VyronBlushMid,
    bgBottom = VyronBlushEnd,
    glassFill = Color.White.copy(alpha = 0.76f),
    glassFillElevated = Color.White.copy(alpha = 0.90f),
    glassBorder = Color.White.copy(alpha = 0.95f),
    glassSpecular = Color.White.copy(alpha = 0.70f),
    shadowColor = VyronMagenta.copy(alpha = 0.14f),
    textPrimary = Color(0xFF21101C),
    textSecondary = Color(0xFF6B4B5F),
    accentMagenta = VyronMagenta,
    accentMagentaDeep = VyronMagentaDeep,
    accentGold = VyronGold,
)

private val DarkGlassPalette = VyronGlassPalette(
    isDark = true,
    bgTop = VyronObsidianTop,
    bgMid = VyronObsidianMid,
    bgBottom = VyronObsidianEnd,
    glassFill = VyronDarkCard.copy(alpha = 0.76f),
    glassFillElevated = Color(0xFF391C34).copy(alpha = 0.88f),
    glassBorder = Color.White.copy(alpha = 0.18f),
    glassSpecular = Color.White.copy(alpha = 0.12f),
    shadowColor = Color.Black.copy(alpha = 0.45f),
    textPrimary = Color(0xFFFDF2F7),
    textSecondary = Color(0xFFD1B3C4),
    accentMagenta = VyronMagentaBright,
    accentMagentaDeep = VyronMagenta,
    accentGold = VyronGoldBright,
)

private val VyronLightColorScheme = lightColorScheme(
    primary = VyronMagenta,
    onPrimary = Color.White,
    primaryContainer = VyronRoseSoft,
    onPrimaryContainer = VyronMagentaDeep,
    secondary = VyronGold,
    onSecondary = Color(0xFF231900),
    secondaryContainer = Color(0xFFFFF3CC),
    onSecondaryContainer = VyronGoldDeep,
    tertiary = Color(0xFF8E24AA),
    background = VyronBlushLight,
    onBackground = Color(0xFF21101C),
    surface = Color.White,
    onSurface = Color(0xFF21101C),
    surfaceVariant = Color(0xFFF9E6EE),
    onSurfaceVariant = Color(0xFF6B4B5F),
    outline = Color(0xFFE7C6D5),
    error = StatusCrimson,
)

private val VyronDarkColorScheme = darkColorScheme(
    primary = VyronMagentaBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A1032),
    onPrimaryContainer = Color(0xFFFFD8E4),
    secondary = VyronGoldBright,
    onSecondary = Color(0xFF2B2000),
    secondaryContainer = Color(0xFF4B3900),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFFCE93D8),
    background = VyronObsidianTop,
    onBackground = Color(0xFFFDF2F7),
    surface = VyronDarkSurface,
    onSurface = Color(0xFFFDF2F7),
    surfaceVariant = VyronDarkCard,
    onSurfaceVariant = Color(0xFFD1B3C4),
    outline = Color(0xFF5A374C),
    error = Color(0xFFFF6B6B),
)

private val VyronShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun VyronTheme(
    preferredTheme: String = "system",
    content: @Composable () -> Unit
) {
    val darkTheme = when (preferredTheme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val glassPalette = if (darkTheme) DarkGlassPalette else LightGlassPalette
    val colorScheme = if (darkTheme) VyronDarkColorScheme else VyronLightColorScheme

    CompositionLocalProvider(LocalVyronGlass provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VyronTypography,
            shapes = VyronShapes,
            content = content
        )
    }
}
