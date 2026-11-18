package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MoodTraxDarkColorScheme = darkColorScheme(
    primary = LuminousPurple,
    onPrimary = PureWhite,
    primaryContainer = DeepPlum,
    onPrimaryContainer = SoftViolet,
    secondary = ElectricCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepCyan,
    onSecondaryContainer = MistCyan,
    tertiary = SoftViolet,
    onTertiary = ObsidianBlack,
    tertiaryContainer = MidnightPlum,
    onTertiaryContainer = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = SurfaceDark,
    onSurface = PureWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MidnightVoid,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceCard,
    surfaceContainerHighest = SurfaceElevated,
    outline = OutlineGlow,
    outlineVariant = OutlineSubtle,
    error = ErrorRose,
    onError = ObsidianBlack
)

val MoodTraxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MoodTraxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MoodTraxDarkColorScheme,
        typography = MoodTraxTypography,
        shapes = MoodTraxShapes,
        content = content
    )
}
