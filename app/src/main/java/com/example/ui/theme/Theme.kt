package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VoltXnesColorScheme = darkColorScheme(
    primary = VxElectricBlue,
    onPrimary = VxVoidBlack,
    primaryContainer = VxElectricBlueContainer,
    onPrimaryContainer = VxWhite,
    secondary = VxCyanPulse,
    onSecondary = VxVoidBlack,
    secondaryContainer = VxSurfaceElevated,
    onSecondaryContainer = VxCyanPulse,
    tertiary = VxAvailableGreen,
    onTertiary = VxVoidBlack,
    background = VxVoidBlack,
    onBackground = VxWhite,
    surface = VxDeepNavy,
    onSurface = VxWhite,
    surfaceVariant = VxSurfaceCard,
    onSurfaceVariant = VxTextSecondary,
    surfaceContainerLowest = VxVoidBlack,
    surfaceContainerLow = VxDeepNavy,
    surfaceContainer = VxSurfaceCard,
    surfaceContainerHigh = VxSurfaceElevated,
    surfaceContainerHighest = VxSurfaceBright,
    outline = VxBorderSubtle,
    outlineVariant = VxBorderElectric,
    error = VxOccupiedRed,
    onError = VxWhite,
    errorContainer = VxOccupiedRedBg,
    onErrorContainer = VxOccupiedRed,
)

private val VoltXnesShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoltXnesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VoltXnesColorScheme,
        typography = Typography,
        shapes = VoltXnesShapes,
        content = content,
    )
}
