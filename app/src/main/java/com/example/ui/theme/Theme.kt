package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DeadFrequencyColorScheme = darkColorScheme(
    primary = DesertAmber,
    onPrimary = NightAsphalt,
    primaryContainer = SunsetCopper,
    onPrimaryContainer = WarmBone,
    secondary = RadioPhosphor,
    onSecondary = NightAsphalt,
    secondaryContainer = DuskViolet,
    onSecondaryContainer = WarmBone,
    tertiary = GoldenSand,
    onTertiary = NightAsphalt,
    background = NightAsphalt,
    onBackground = WarmBone,
    surface = CanyonSlate,
    onSurface = WarmBone,
    surfaceVariant = CharredRust,
    onSurfaceVariant = MutedDust,
    error = WarningRed,
    onError = WarmBone,
    outline = MutedDust.copy(alpha = 0.4f)
)

private val DeadFrequencyShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

@Composable
fun DeadFrequencyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DeadFrequencyColorScheme,
        typography = DeadFrequencyTypography,
        shapes = DeadFrequencyShapes,
        content = content
    )
}
