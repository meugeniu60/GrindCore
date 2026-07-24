package com.neverland.grindcore.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = DeepBlack,
    secondary = NeonBlue,
    onSecondary = DeepBlack,
    tertiary = NeonPink,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = androidx.compose.ui.graphics.Color.White,
    surface = PanelBlack,
    onSurface = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF151821),
    onSurfaceVariant = MutedGray,
    outline = NeonBlue.copy(alpha = 0.55f),
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = NeonGreen,
    onPrimary = DeepBlack,
    secondary = NeonBlue,
    tertiary = NeonPink,
    background = DeepBlack,
    onBackground = androidx.compose.ui.graphics.Color.White,
    surface = PanelBlack,
    onSurface = androidx.compose.ui.graphics.Color.White,
    error = ErrorRed
)

@Composable
fun GrindCoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme || !dynamicColor) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
