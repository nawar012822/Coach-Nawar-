package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private fun CoachPalette.toDarkColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = primary,
    secondary = secondary,
    onSecondary = bg,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = secondary,
    tertiary = tertiary,
    onTertiary = bg,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = tertiary,
    background = bg,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = surfaceElevated,
    onSurfaceVariant = textSecondary,
    surfaceContainerLowest = bg,
    surfaceContainerLow = surface,
    surfaceContainer = surfaceElevated,
    surfaceContainerHigh = surfaceHighest,
    surfaceContainerHighest = surfaceHighest,
    outline = border,
    outlineVariant = border,
    error = error,
    onError = textPrimary,
    errorContainer = errorContainer,
    onErrorContainer = error
)

private fun CoachPalette.toLightColorScheme() = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = primary,
    secondary = secondary,
    onSecondary = onPrimary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = secondary,
    tertiary = tertiary,
    onTertiary = onPrimary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = tertiary,
    background = bg,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = surfaceElevated,
    onSurfaceVariant = textSecondary,
    surfaceContainerLowest = surface,
    surfaceContainerLow = bg,
    surfaceContainer = surfaceElevated,
    surfaceContainerHigh = surfaceHighest,
    surfaceContainerHighest = surfaceHighest,
    outline = border,
    outlineVariant = border,
    error = error,
    onError = onPrimary,
    errorContainer = errorContainer,
    onErrorContainer = error
)

private val CoachGymShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CoachGymTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkCoachPalette else LightCoachPalette
    val colorScheme = if (darkTheme) palette.toDarkColorScheme() else palette.toLightColorScheme()

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalCoachPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = CoachGymShapes,
            content = content
        )
    }
}
