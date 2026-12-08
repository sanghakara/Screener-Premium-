package com.example.ui.theme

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
data class MarketColors(
    val bullish: Color,
    val bullishContainer: Color,
    val bearish: Color,
    val bearishContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val cyanAccent: Color,
    val violetAccent: Color,
    val hairline: Color
)

private val DarkMarketColors = MarketColors(
    bullish = ElectricEmerald,
    bullishContainer = ElectricEmeraldContainer,
    bearish = CoralCrimson,
    bearishContainer = CoralCrimsonContainer,
    warning = SignalAmber,
    warningContainer = SignalAmberContainer,
    cyanAccent = IceCyan,
    violetAccent = VioletOverlay,
    hairline = ObsidianBorder
)

private val LightMarketColors = MarketColors(
    bullish = DeepEmerald,
    bullishContainer = DeepEmeraldContainer,
    bearish = DeepCrimson,
    bearishContainer = DeepCrimsonContainer,
    warning = DeepAmber,
    warningContainer = DeepAmberContainer,
    cyanAccent = DeepCyan,
    violetAccent = Color(0xFF7C3AED),
    hairline = DaylightBorder
)

val LocalMarketColors = staticCompositionLocalOf { DarkMarketColors }

private val VantageDarkColorScheme = darkColorScheme(
    primary = ElectricEmerald,
    onPrimary = Color(0xFF002114),
    primaryContainer = ElectricEmeraldContainer,
    onPrimaryContainer = ElectricEmeraldOnContainer,
    secondary = SignalAmber,
    onSecondary = Color(0xFF2B1B00),
    secondaryContainer = SignalAmberContainer,
    onSecondaryContainer = SignalAmberOnContainer,
    tertiary = IceCyan,
    onTertiary = Color(0xFF002336),
    tertiaryContainer = IceCyanContainer,
    onTertiaryContainer = IceCyanOnContainer,
    error = CoralCrimson,
    onError = Color(0xFF3B050D),
    errorContainer = CoralCrimsonContainer,
    onErrorContainer = CoralCrimsonOnContainer,
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = ObsidianSurface,
    onSurface = InkPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1D283A)
)

private val VantageLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = DeepEmeraldContainer,
    onPrimaryContainer = Color(0xFF002114),
    secondary = DeepAmber,
    onSecondary = Color.White,
    secondaryContainer = DeepAmberContainer,
    onSecondaryContainer = Color(0xFF2B1B00),
    tertiary = DeepCyan,
    onTertiary = Color.White,
    error = DeepCrimson,
    onError = Color.White,
    errorContainer = DeepCrimsonContainer,
    onErrorContainer = Color(0xFF410009),
    background = DaylightBg,
    onBackground = DaylightInkPrimary,
    surface = DaylightSurface,
    onSurface = DaylightInkPrimary,
    surfaceVariant = DaylightSurfaceElevated,
    onSurfaceVariant = DaylightInkSecondary,
    outline = DaylightBorder,
    outlineVariant = Color(0xFFE2E8F0)
)

val VantageShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun VantageTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VantageDarkColorScheme else VantageLightColorScheme
    val marketColors = if (darkTheme) DarkMarketColors else LightMarketColors

    CompositionLocalProvider(LocalMarketColors provides marketColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VantageTypography,
            shapes = VantageShapes,
            content = content
        )
    }
}
