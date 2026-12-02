package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val BablaDarkColorScheme = darkColorScheme(
    primary = BablaCrimson,
    onPrimary = BablaObsidianDeep,
    primaryContainer = BablaCrimsonGlow,
    onPrimaryContainer = BablaTextPrimary,
    secondary = BablaGold,
    onSecondary = BablaObsidianDeep,
    secondaryContainer = BablaSurfaceElevated,
    onSecondaryContainer = BablaGold,
    tertiary = BablaEmerald,
    onTertiary = BablaTextPrimary,
    background = BablaObsidian,
    onBackground = BablaTextPrimary,
    surface = BablaSurface,
    onSurface = BablaTextPrimary,
    surfaceVariant = BablaSurfaceElevated,
    onSurfaceVariant = BablaTextSecondary,
    outline = BablaOutline,
    error = BablaCrimson,
    onError = BablaObsidianDeep
)

val BablaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BablaTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BablaDarkColorScheme,
        typography = BablaTypography,
        shapes = BablaShapes,
        content = content
    )
}
