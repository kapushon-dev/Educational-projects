package com.example.passwordmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val CyberDarkColorScheme = darkColorScheme(
    primary = CyberColors.PrimaryNeon,
    onPrimary = CyberColors.OnPrimary,
    primaryContainer = CyberColors.PrimaryContainer,
    onPrimaryContainer = CyberColors.OnPrimaryContainer,
    secondary = CyberColors.SecondaryNeon,
    onSecondary = CyberColors.OnSecondary,
    secondaryContainer = CyberColors.SecondaryContainer,
    onSecondaryContainer = CyberColors.OnSecondaryContainer,
    tertiary = CyberColors.TertiaryNeon,
    onTertiary = CyberColors.OnTertiary,
    tertiaryContainer = CyberColors.TertiaryContainer,
    onTertiaryContainer = CyberColors.OnTertiaryContainer,
    background = CyberColors.Background,
    onBackground = CyberColors.OnSurface,
    surface = CyberColors.Surface,
    onSurface = CyberColors.OnSurface,
    surfaceVariant = CyberColors.SurfaceVariant,
    onSurfaceVariant = CyberColors.OnSurfaceVariant,
    surfaceDim = CyberColors.Background,
    surfaceBright = CyberColors.SurfaceVariant,
    surfaceContainerLowest = CyberColors.Background,
    surfaceContainerLow = CyberColors.SurfacePanel,
    surfaceContainer = CyberColors.SurfacePanel,
    surfaceContainerHigh = CyberColors.SurfacePanelHigh,
    surfaceContainerHighest = CyberColors.SurfaceVariant,
    outline = CyberColors.Outline,
    outlineVariant = CyberColors.OutlineVariant,
    error = CyberColors.ErrorNeon,
    onError = CyberColors.OnError,
    errorContainer = CyberColors.ErrorContainer,
    onErrorContainer = CyberColors.OnErrorContainer
)

/** Застосовує єдину темну кібер-тему до всього інтерфейсу. */
@Composable
fun PasswordManagerTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialTheme(
            colorScheme = CyberDarkColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
