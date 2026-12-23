package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TakaLightColorScheme = lightColorScheme(
    primary = VolcanoPurple,
    onPrimary = PureWhite,
    primaryContainer = LightPink,
    onPrimaryContainer = VolcanoPurpleDeep,
    secondary = VolcanoGold,
    onSecondary = PureWhite,
    secondaryContainer = SoftRosePink,
    onSecondaryContainer = RoseText,
    tertiary = VolcanoPurpleBright,
    onTertiary = PureWhite,
    background = BabyPink,
    onBackground = RoseText,
    surface = PureWhite,
    onSurface = RoseText,
    surfaceVariant = PastelPink,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PastelPink,
    surfaceContainer = BabyPink,
    surfaceContainerHigh = LightPink,
    surfaceContainerHighest = SoftRosePink,
    outline = SoftRosePink,
    outlineVariant = LightPink,
    error = StatusFailed,
    onError = PureWhite,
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
        colorScheme = TakaLightColorScheme,
        typography = TakaTypography,
        shapes = TakaShapes,
        content = content
    )
}
