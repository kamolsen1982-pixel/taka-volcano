package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TakaDarkColorScheme = darkColorScheme(
    primary = VolcanoPurple,
    onPrimary = TextWhite,
    primaryContainer = VolcanoPurpleContainer,
    onPrimaryContainer = VolcanoPurpleBright,
    secondary = VolcanoGold,
    onSecondary = Color(0xFF1A1200),
    secondaryContainer = VolcanoGoldContainer,
    onSecondaryContainer = VolcanoGold,
    tertiary = VolcanoPurpleBright,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = TextWhite,
    surface = ObsidianSurface,
    onSurface = TextWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = DeepBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHighlight,
    surfaceContainerHighest = Color(0xFF2F214C),
    outline = BorderViolet,
    outlineVariant = Color(0xFF241A3B),
    error = StatusFailed,
    onError = TextWhite,
    errorContainer = StatusFailedBg,
    onErrorContainer = StatusFailed
)

val TakaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TakaVolcanoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TakaDarkColorScheme,
        typography = TakaTypography,
        shapes = TakaShapes,
        content = content
    )
}
