package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GamePulseDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBg,
    primaryContainer = NeonIndigo,
    onPrimaryContainer = TextPrimary,
    secondary = CyberViolet,
    onSecondary = TextPrimary,
    secondaryContainer = ElevatedGlassBg,
    onSecondaryContainer = TextPrimary,
    tertiary = SunsetAmber,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedGlassBg,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderBright,
    error = NeonRose,
    onError = TextPrimary
)

private val GamePulseLightColorScheme = lightColorScheme(
    primary = LightZavioPalette.accentBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EDFF),
    onPrimaryContainer = Color(0xFF0A2E5C),
    secondary = LightZavioPalette.accentViolet,
    onSecondary = Color.White,
    secondaryContainer = LightZavioPalette.surfaceElevated,
    onSecondaryContainer = LightZavioPalette.textPrimary,
    tertiary = LightZavioPalette.accentAmber,
    onTertiary = Color.White,
    background = LightZavioPalette.background,
    onBackground = LightZavioPalette.textPrimary,
    surface = LightZavioPalette.surface,
    onSurface = LightZavioPalette.textPrimary,
    surfaceVariant = LightZavioPalette.surfaceElevated,
    onSurfaceVariant = LightZavioPalette.textSecondary,
    outline = LightZavioPalette.borderBright,
    error = LightZavioPalette.accentRose,
    onError = Color.White
)

val GamePulseShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

object ZavioTheme {
    val colors: ZavioPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalZavioPalette.current
}

@Composable
fun GamePulseTheme(
    isArabic: Boolean = false,
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (isDarkTheme) DarkZavioPalette else LightZavioPalette
    val colorScheme = if (isDarkTheme) GamePulseDarkColorScheme else GamePulseLightColorScheme

    CompositionLocalProvider(LocalZavioPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isArabic = isArabic),
            shapes = GamePulseShapes,
            content = content
        )
    }
}
