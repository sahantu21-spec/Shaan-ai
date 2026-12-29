package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

val CyberPanelShape = RoundedCornerShape(
    topStart = 6.dp,
    topEnd = 22.dp,
    bottomEnd = 6.dp,
    bottomStart = 22.dp
)

val CyberFieldShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 14.dp,
    bottomEnd = 4.dp,
    bottomStart = 14.dp
)

val CyberSmallShape = RoundedCornerShape(
    topStart = 3.dp,
    topEnd = 10.dp,
    bottomEnd = 3.dp,
    bottomStart = 10.dp
)

private val CyberDarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = CanvasBg,
    primaryContainer = SurfaceBg,
    onPrimaryContainer = Ink,
    secondary = AccentAction,
    onSecondary = Ink,
    secondaryContainer = FieldBg,
    onSecondaryContainer = InkDim,
    tertiary = SignalUp,
    onTertiary = CanvasBg,
    background = CanvasBg,
    onBackground = Ink,
    surface = SurfaceBg,
    onSurface = Ink,
    surfaceVariant = FieldBg,
    onSurfaceVariant = InkDim,
    outline = FieldBorder,
    outlineVariant = Line,
    error = SignalDown,
    onError = CanvasBg,
    errorContainer = ErrorBg,
    onErrorContainer = Ink
)

private val CyberShapes = Shapes(
    small = CyberSmallShape,
    medium = CyberFieldShape,
    large = CyberPanelShape
)

@Composable
fun TradingSignalBotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = TradingTypography,
        shapes = CyberShapes,
        content = content
    )
}
