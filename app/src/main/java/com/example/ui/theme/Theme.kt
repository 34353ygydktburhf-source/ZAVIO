package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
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

val GamePulseShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun GamePulseTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GamePulseDarkColorScheme,
        typography = buildAppTypography(isArabic = isArabic),
        shapes = GamePulseShapes,
        content = content
    )
}
