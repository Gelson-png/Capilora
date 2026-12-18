package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CapiloraLightColors = lightColorScheme(
    primary = GingerOrange,
    onPrimary = PureWhite,
    primaryContainer = GingerSoftContainer,
    onPrimaryContainer = GingerOnContainer,
    secondary = NaturalGreen,
    onSecondary = PureWhite,
    secondaryContainer = NaturalGreenLight,
    onSecondaryContainer = NaturalGreenDeep,
    tertiary = SoftGold,
    onTertiary = PureWhite,
    tertiaryContainer = SoftGoldLight,
    onTertiaryContainer = SoftGoldDeep,
    background = WarmPorcelain,
    onBackground = EspressoInk,
    surface = PureWhite,
    onSurface = EspressoInk,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = WarmTaupe,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftBeige,
    surfaceContainer = WarmNude,
    surfaceContainerHigh = SoftRose,
    outline = WarmOutline,
    outlineVariant = SubtleDivider,
    error = SoftRoseDeep,
    onError = PureWhite
)

private val ColorMixRoseDark = androidx.compose.ui.graphics.Color(0xFF392723)

private val CapiloraDarkColors = darkColorScheme(
    primary = DarkGinger,
    onPrimary = DarkBackground,
    primaryContainer = DarkGingerContainer,
    onPrimaryContainer = GingerSoftContainer,
    secondary = DarkGreen,
    onSecondary = DarkBackground,
    secondaryContainer = DarkGreenContainer,
    onSecondaryContainer = NaturalGreenLight,
    tertiary = DarkGold,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = SoftGoldLight,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = ColorMixRoseDark,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant
)

val CapiloraShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CapiloraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CapiloraDarkColors else CapiloraLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CapiloraTypography,
        shapes = CapiloraShapes,
        content = content
    )
}
