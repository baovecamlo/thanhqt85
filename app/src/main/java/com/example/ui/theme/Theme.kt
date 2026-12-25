package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TvOSDarkColorScheme = darkColorScheme(
    primary = GlacierCyan,
    onPrimary = MidnightSky,
    primaryContainer = DeepSlate,
    onPrimaryContainer = PureWhite,
    secondary = IceBlue,
    onSecondary = MidnightSky,
    tertiary = AmberGlow,
    onTertiary = MidnightSky,
    background = MidnightSky,
    onBackground = PureWhite,
    surface = DeepSlate,
    onSurface = PureWhite,
    surfaceVariant = LiquidGlassModalFill,
    onSurfaceVariant = SoftWhite,
    outline = LiquidGlassBorder,
    outlineVariant = LiquidGlassBorderSubtle,
    error = CoralSoft,
    onError = PureWhite,
)

private val TvOSShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun TvOSLauncherTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TvOSDarkColorScheme,
        typography = TvOSTypography,
        shapes = TvOSShapes,
        content = content,
    )
}
