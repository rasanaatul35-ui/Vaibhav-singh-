package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ShieldPalette(
    val navyDeep: Color = NavyDeep,
    val navySurface: Color = NavySurface,
    val navyElevated: Color = NavyElevated,
    val navyBorder: Color = NavyBorder,
    val cardSkySurface: Color = CardSkySurface,
    val cardSkyBorder: Color = CardSkyBorder,
    val skyBlueAccent: Color = SkyBlueAccent,
    val skyBlueSoft: Color = SkyBlueSoft,
    val sosRed: Color = SosRed,
    val sosRedBright: Color = SosRedBright,
    val sosRedDark: Color = SosRedDark,
    val sosContainer: Color = SosContainer,
    val alertOrange: Color = AlertOrange,
    val alertOrangeBright: Color = AlertOrangeBright,
    val alertContainer: Color = AlertContainer,
    val safeGreen: Color = SafeGreen,
    val safeGreenBright: Color = SafeGreenBright,
    val safeContainer: Color = SafeContainer,
    val textWhite: Color = TextWhite,
    val textSlate: Color = TextSlate,
    val textMuted: Color = TextMuted
)

val LocalShieldPalette = staticCompositionLocalOf { ShieldPalette() }

private val DisasterShieldColorScheme = darkColorScheme(
    primary = SkyBlueAccent,
    onPrimary = NavyDeep,
    primaryContainer = CardSkySurface,
    onPrimaryContainer = SkyBlueSoft,
    secondary = AlertOrange,
    onSecondary = NavyDeep,
    secondaryContainer = AlertContainer,
    onSecondaryContainer = AlertOrangeBright,
    tertiary = SafeGreen,
    onTertiary = NavyDeep,
    tertiaryContainer = SafeContainer,
    onTertiaryContainer = SafeGreenBright,
    error = SosRed,
    onError = TextWhite,
    errorContainer = SosContainer,
    onErrorContainer = SosRedBright,
    background = NavyDeep,
    onBackground = TextWhite,
    surface = NavySurface,
    onSurface = TextWhite,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSlate,
    outline = NavyBorder,
    outlineVariant = CardSkyBorder
)

private val DisasterShieldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DisasterShieldTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalShieldPalette provides ShieldPalette()) {
        MaterialTheme(
            colorScheme = DisasterShieldColorScheme,
            typography = DisasterShieldTypography,
            shapes = DisasterShieldShapes,
            content = content
        )
    }
}
