package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalBrainOnPalette = staticCompositionLocalOf { SunnyPaperPalette }

val BrainOnColors: BrainOnPalette
    @Composable get() = LocalBrainOnPalette.current

val CipherShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CipherRecallTheme(
    appTheme: AppTheme = AppTheme.SUNNY_PAPER,
    content: @Composable () -> Unit
) {
    val palette = appTheme.palette()
    val colorScheme = lightColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        primaryContainer = palette.badgeBg,
        onPrimaryContainer = palette.badgeText,
        secondary = palette.accent,
        onSecondary = palette.onAccent,
        secondaryContainer = palette.badgeBg,
        onSecondaryContainer = palette.badgeText,
        tertiary = palette.correct,
        onTertiary = palette.onAccent,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.card,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.badgeBg,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerLowest = palette.background,
        surfaceContainerLow = palette.card,
        surfaceContainer = palette.card,
        outline = palette.cardBorder,
        outlineVariant = palette.cardBorder,
        error = palette.wrong,
        onError = palette.onAccent,
        errorContainer = palette.wrongBg,
        onErrorContainer = palette.wrong
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    CompositionLocalProvider(LocalBrainOnPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CipherTypography,
            shapes = CipherShapes,
            content = content
        )
    }
}
