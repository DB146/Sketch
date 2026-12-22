package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SketchLightColorScheme = lightColorScheme(
    primary = InkPrimary,
    onPrimary = PureWhite,
    primaryContainer = DockSurfaceMuted,
    onPrimaryContainer = InkPrimary,
    secondary = InkSecondary,
    onSecondary = PureWhite,
    secondaryContainer = DockSurfaceMuted,
    onSecondaryContainer = InkPrimary,
    tertiary = AccentVermilion,
    onTertiary = PureWhite,
    tertiaryContainer = AccentVermilionContainer,
    onTertiaryContainer = AccentVermilion,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = DockSurface,
    onSurface = InkPrimary,
    surfaceVariant = DockSurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = DockBorder,
    outlineVariant = DockBorder,
    error = AccentVermilion,
    onError = PureWhite,
    errorContainer = AccentVermilionContainer,
    onErrorContainer = AccentVermilion,
)

private val SketchShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SketchTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SketchLightColorScheme,
        typography = SketchTypography,
        shapes = SketchShapes,
        content = content,
    )
}
