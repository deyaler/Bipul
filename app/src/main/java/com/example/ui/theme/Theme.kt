package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldDark,
    tertiary = ArchiveBlue,
    onTertiary = Color.White,
    tertiaryContainer = ArchiveBlueSoft,
    onTertiaryContainer = ArchiveBlue,
    error = MemorialRed,
    onError = Color.White,
    errorContainer = MemorialSoft,
    onErrorContainer = MemorialRedDark,
    background = SurfaceBg,
    onBackground = InkText,
    surface = CardWhite,
    onSurface = InkText,
    surfaceVariant = EmeraldLight,
    onSurfaceVariant = SoftText,
    outline = BorderSubtle,
    outlineVariant = BorderSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4ADEA9),
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldSoft,
    secondary = Color(0xFFE3B857),
    onSecondary = Color(0xFF2B1E02),
    secondaryContainer = Color(0xFF3E2D08),
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF8AC3E3),
    onTertiary = Color(0xFF0A2A3D),
    error = Color(0xFFF28B96),
    onError = Color(0xFF4A0C15),
    errorContainer = Color(0xFF4C171E),
    onErrorContainer = MemorialSoft,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SmritirDeyalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
