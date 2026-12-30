package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MeridianColorScheme = darkColorScheme(
    primary = SignalEmerald,
    onPrimary = InkDark,
    primaryContainer = ElevatedCard,
    onPrimaryContainer = SignalEmerald,
    secondary = HighwayAmber,
    onSecondary = InkDark,
    secondaryContainer = SlateSurface,
    onSecondaryContainer = HighwayAmber,
    tertiary = MaritimeCyan,
    onTertiary = InkDark,
    background = ObsidianCanvas,
    onBackground = InkWhite,
    surface = SlateSurface,
    onSurface = InkWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = StrongBorder,
    error = CriticalCoral,
    onError = InkWhite,
)

val MeridianShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun MeridianTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MeridianColorScheme,
        typography = MeridianTypography,
        shapes = MeridianShapes,
        content = content,
    )
}
