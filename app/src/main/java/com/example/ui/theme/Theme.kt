package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorSoft = androidx.compose.ui.graphics.Color(0xFFFDA4AF)

private val GyroMouseDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = InkPrimary,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueBright,
    secondary = LuminousViolet,
    onSecondary = InkPrimary,
    secondaryContainer = LuminousVioletContainer,
    onSecondaryContainer = LuminousVioletBright,
    tertiary = CyberCyan,
    onTertiary = ObsidianVoid,
    tertiaryContainer = CyberCyanContainer,
    onTertiaryContainer = CyberCyan,
    background = ObsidianVoid,
    onBackground = InkPrimary,
    surface = ObsidianBase,
    onSurface = InkPrimary,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceBright,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = AlertRose,
    onError = InkPrimary,
    errorContainer = AlertRoseContainer,
    onErrorContainer = ColorErrorSoft,
)

val GyroMouseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GyroMouseTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = GyroMouseDarkColorScheme,
        typography = GyroMouseTypography,
        shapes = GyroMouseShapes,
        content = content,
    )
}
