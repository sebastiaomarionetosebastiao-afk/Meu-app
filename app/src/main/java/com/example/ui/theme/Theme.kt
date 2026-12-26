package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WallpaperWorldDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = CrispWhite,
    primaryContainer = DeepPurpleContainer,
    onPrimaryContainer = SoftPurple,
    secondary = ElectricCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepCyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = NeonBlue,
    onTertiary = CrispWhite,
    background = ObsidianBlack,
    onBackground = CrispWhite,
    surface = DeepGraphite,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedGraphite,
    onSurfaceVariant = CoolSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepGraphite,
    surfaceContainer = ElevatedGraphite,
    surfaceContainerHigh = CardGraphite,
    surfaceContainerHighest = BorderGraphite,
    outline = BorderGraphite,
    outlineVariant = CardGraphite,
    error = ErrorRed,
    onError = CrispWhite
)

val WallpaperWorldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WallpaperWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WallpaperWorldDarkColorScheme,
        typography = WallpaperWorldTypography,
        shapes = WallpaperWorldShapes,
        content = content
    )
}
