package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Default Dark Canvas constants (preserved for static accents & non-composable defaults)
val ObsidianBg = Color(0xFF09090C)
val MidnightSurface = Color(0xFF15151A)
val ElevatedGlassBg = Color(0xFF1E1E26)

// Subtle Frosted & Hairline Surfaces
val GlassFillLight = Color(0xFF18181F)
val GlassFillSubtle = Color(0xFF121217)
val GlassFillDark = Color(0xCC18181E)
val GlassBorderBright = Color(0x24FFFFFF)
val GlassBorderDim = Color(0x12FFFFFF)

// Calm Modern iOS Accents
val ElectricCyan = Color(0xFF0A84FF)
val NeonIndigo = Color(0xFF5E5CE6)
val CyberViolet = Color(0xFF8E7CFF)
val EmeraldPulse = Color(0xFF30D158)
val SunsetAmber = Color(0xFFFF9F0A)
val NeonRose = Color(0xFFFF453A)

// Typography Colors
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFF9E9EA9)
val TextMuted = Color(0xFF6B6B76)

@Immutable
data class ZavioPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundTop: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceCard: Color,
    val surfaceFrosted: Color,
    val borderDim: Color,
    val borderBright: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentBlue: Color,
    val accentIndigo: Color,
    val accentViolet: Color,
    val accentEmerald: Color,
    val accentAmber: Color,
    val accentRose: Color,
    val navBarFill: Color,
    val navBarIndicator: Color,
    val selectedChipBg: Color,
    val onSelectedChip: Color,
    val disabledBg: Color
) {
    val glassBorder: Color get() = borderDim
    val glassFill: Color get() = surfaceElevated
    val textTertiary: Color get() = textMuted
}

val DarkZavioPalette = ZavioPalette(
    isDark = true,
    background = ObsidianBg,
    backgroundTop = Color(0xFF0E0E14),
    surface = MidnightSurface,
    surfaceElevated = ElevatedGlassBg,
    surfaceCard = Color(0xFF141620),
    surfaceFrosted = Color(0xD405070E),
    borderDim = GlassBorderDim,
    borderBright = GlassBorderBright,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
    accentBlue = ElectricCyan,
    accentIndigo = NeonIndigo,
    accentViolet = CyberViolet,
    accentEmerald = EmeraldPulse,
    accentAmber = SunsetAmber,
    accentRose = NeonRose,
    navBarFill = Color(0xD918181E),
    navBarIndicator = Color(0x24FFFFFF),
    selectedChipBg = TextPrimary,
    onSelectedChip = ObsidianBg,
    disabledBg = Color(0xFF2C2C34)
)

val LightZavioPalette = ZavioPalette(
    isDark = false,
    background = Color(0xFFF4F6FA),
    backgroundTop = Color(0xFFEAEFF8),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFECEFF6),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceFrosted = Color(0xD4D4DEEC),
    borderDim = Color(0x170F172A),
    borderBright = Color(0x2B0F172A),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF525C70),
    textMuted = Color(0xFF838EA3),
    accentBlue = Color(0xFF0070E0),
    accentIndigo = Color(0xFF4F46E5),
    accentViolet = Color(0xFF7C3AED),
    accentEmerald = Color(0xFF16A34A),
    accentAmber = Color(0xFFD97706),
    accentRose = Color(0xFFDC2626),
    navBarFill = Color(0xEDFFFFFF),
    navBarIndicator = Color(0x120F172A),
    selectedChipBg = Color(0xFF0F172A),
    onSelectedChip = Color(0xFFFFFFFF),
    disabledBg = Color(0xFFDDE2EC)
)

val LocalZavioPalette = staticCompositionLocalOf { DarkZavioPalette }
