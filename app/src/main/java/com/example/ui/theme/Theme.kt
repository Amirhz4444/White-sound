package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AvaDarkColorScheme = darkColorScheme(
    primary = SanctuaryTeal,
    onPrimary = SanctuaryTealDark,
    primaryContainer = NightElevated,
    onPrimaryContainer = SanctuaryTeal,
    secondary = SanctuaryAmber,
    onSecondary = SanctuaryAmberDark,
    secondaryContainer = SanctuaryAmberContainer,
    onSecondaryContainer = SanctuaryAmber,
    tertiary = SanctuarySage,
    onTertiary = NightBase,
    background = NightBase,
    onBackground = MoonAlabaster,
    surface = NightSurface,
    onSurface = MoonAlabaster,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = NightBase,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = NightElevated,
    surfaceContainerHighest = NightOutline,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
    error = SanctuaryCoral,
    onError = NightBase
)

private val AvaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AvaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AvaDarkColorScheme,
        typography = AvaTypography,
        shapes = AvaShapes,
        content = content
    )
}
