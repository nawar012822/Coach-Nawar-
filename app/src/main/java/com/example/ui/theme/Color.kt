package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Calm, minimalist neutral slate palette with a crisp blue accent.
 * Supports both refined Dark Mode (default) and clean Light Mode.
 */
@Immutable
data class CoachPalette(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceHighest: Color,
    val border: Color,
    val primary: Color,
    val primaryDim: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val success: Color,
    val successContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val error: Color,
    val errorContainer: Color
)

val DarkBgStatic = Color(0xFF0D0F14)
val DarkSurfaceStatic = Color(0xFF161920)
val LightBgStatic = Color(0xFFF5F7FA)
val LightSurfaceStatic = Color(0xFFFFFFFF)

val DarkCoachPalette = CoachPalette(
    bg = DarkBgStatic,
    surface = DarkSurfaceStatic,
    surfaceElevated = Color(0xFF1F242E),
    surfaceHighest = Color(0xFF282E3B),
    border = Color(0xFF2D3442),
    primary = Color(0xFF5B9BFF),
    primaryDim = Color(0xFF3E7FE0),
    primaryContainer = Color(0xFF192B4A),
    onPrimary = Color(0xFF061124),
    secondary = Color(0xFF38BDF8),
    secondaryContainer = Color(0xFF0E293D),
    tertiary = Color(0xFFF4728C),
    tertiaryContainer = Color(0xFF3A1822),
    amber = Color(0xFFF5B041),
    amberContainer = Color(0xFF332610),
    success = Color(0xFF34D399),
    successContainer = Color(0xFF0E2B22),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF9AA6B8),
    textMuted = Color(0xFF6B778B),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF381619)
)

val LightCoachPalette = CoachPalette(
    bg = LightBgStatic,
    surface = LightSurfaceStatic,
    surfaceElevated = Color(0xFFEDF1F7),
    surfaceHighest = Color(0xFFE2E8F0),
    border = Color(0xFFD5DCE6),
    primary = Color(0xFF2563EB),
    primaryDim = Color(0xFF1D4ED8),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0284C7),
    secondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFE11D48),
    tertiaryContainer = Color(0xFFFFE4E6),
    amber = Color(0xFFD97706),
    amberContainer = Color(0xFFFEF3C7),
    success = Color(0xFF16A34A),
    successContainer = Color(0xFFDCFCE7),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2)
)

val LocalCoachPalette = staticCompositionLocalOf { DarkCoachPalette }

// Reactive semantic aliases so every screen seamlessly follows Dark & Light Mode
val BgObsidian: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.bg

val SurfaceCard: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.surface

val SurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.surfaceElevated

val SurfaceHighest: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.surfaceHighest

val BorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.border

val NeonLime: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.primary

val NeonLimeDim: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.primaryDim

val NeonLimeContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.primaryContainer

val OnNeonLime: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.onPrimary

val HydrationCyan: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.secondary

val HydrationCyanContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.secondaryContainer

val VitalCoral: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.tertiary

val VitalCoralContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.tertiaryContainer

val EnergyAmber: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.amber

val EnergyAmberContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.amberContainer

val SuccessMint: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.success

val SuccessMintContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.successContainer

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.textMuted

val ErrorRed: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.error

val ErrorRedContainer: Color
    @Composable @ReadOnlyComposable get() = LocalCoachPalette.current.errorContainer
