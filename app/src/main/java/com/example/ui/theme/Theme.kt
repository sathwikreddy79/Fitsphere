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

enum class ThemeMode(val label: String) {
    DARK("Stealth Black"),
    LIGHT("Clean Light"),
    SYSTEM("System Default")
}

private val FitSphereDarkColorScheme = darkColorScheme(
    primary = NeonLime,
    onPrimary = ObsidianBlack,
    primaryContainer = ColorTokens.DarkPrimaryContainer,
    onPrimaryContainer = NeonLimeSoft,
    secondary = ColorTokens.DarkSecondary,
    onSecondary = ObsidianBlack,
    secondaryContainer = ColorTokens.DarkSecondaryContainer,
    onSecondaryContainer = EmeraldPulse,
    tertiary = CyberCyan,
    onTertiary = ObsidianBlack,
    tertiaryContainer = ColorTokens.DarkTertiaryContainer,
    onTertiaryContainer = CyberCyan,
    background = ObsidianBlack,
    onBackground = CrispWhite,
    surface = CharcoalSurface,
    onSurface = CrispWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = CharcoalHigh,
    outline = GlassBorderDark,
    outlineVariant = MutedSlate,
    error = CoralAlert,
    onError = ObsidianBlack
)

private val FitSphereLightColorScheme = lightColorScheme(
    primary = AthleticGreen,
    onPrimary = LightSurface,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = AthleticGreen,
    secondary = AthleticGreenBright,
    onSecondary = LightSurface,
    secondaryContainer = ColorTokens.LightSecondaryContainer,
    onSecondaryContainer = DeepInk,
    tertiary = CyberCyan,
    onTertiary = DeepInk,
    tertiaryContainer = ColorTokens.LightTertiaryContainer,
    onTertiaryContainer = DeepInk,
    background = LightBackground,
    onBackground = DeepInk,
    surface = LightSurface,
    onSurface = DeepInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SlateInk,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightBorder,
    outlineVariant = SlateInk,
    error = CoralAlert,
    onError = LightSurface
)

private object ColorTokens {
    val DarkPrimaryContainer = Color(0xFF181A20)
    val DarkSecondary = Color(0xFFB4BAC5)
    val DarkSecondaryContainer = Color(0xFF121419)
    val DarkTertiaryContainer = Color(0xFF141822)
    val LightSecondaryContainer = Color(0xFFE4E4E7)
    val LightTertiaryContainer = Color(0xFFE0F2FE)
}

val FitSphereShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun FitSphereTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) FitSphereDarkColorScheme else FitSphereLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FitSphereTypography,
        shapes = FitSphereShapes,
        content = content
    )
}
