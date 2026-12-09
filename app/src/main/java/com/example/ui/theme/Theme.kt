package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ObservatoryColorScheme = darkColorScheme(
    primary = SolarGold,
    onPrimary = MidnightCanvas,
    primaryContainer = SolarGoldContainer,
    onPrimaryContainer = SolarGoldSoft,
    secondary = LunarIce,
    onSecondary = MidnightCanvas,
    secondaryContainer = LunarContainer,
    onSecondaryContainer = LunarIce,
    tertiary = TwilightCoral,
    onTertiary = MidnightCanvas,
    tertiaryContainer = TwilightContainer,
    onTertiaryContainer = TwilightCoral,
    background = MidnightCanvas,
    onBackground = InkPrimary,
    surface = DeepSlateSurface,
    onSurface = InkPrimary,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = MidnightCanvas,
    surfaceContainerLow = DeepSlateSurface,
    surfaceContainer = ElevatedCardSurface,
    surfaceContainerHigh = HighCardSurface,
    outline = OutlineSubtle,
    outlineVariant = OutlineVariantDark
)

private val ObservatoryShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ObservatoryColorScheme,
        typography = Typography,
        shapes = ObservatoryShapes,
        content = content
    )
}
