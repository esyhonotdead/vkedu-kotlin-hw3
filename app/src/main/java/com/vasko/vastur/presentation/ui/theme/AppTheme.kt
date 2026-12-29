package com.vasko.vastur.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnSurface,

    secondary = Secondary,
    onSecondary = White,

    background = Background,
    onBackground = OnSurface,

    surface = White,
    inverseOnSurface = White,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLow = CardContainer,
    surfaceContainer = SurfaceContainer,

    outline = Outline,
    outlineVariant = Outline
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
