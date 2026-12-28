package com.bschorno.remind_me.ui.theme

import android.app.Activity
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LocalPersonalStyleColors = staticCompositionLocalOf { PersonalStyleLight }

/** Entry point to the Personal Style tokens that Material has no role for. */
object PersonalStyle {
    val colors: PersonalStyleColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonalStyleColors.current

    /** 120ms for hover and press, 200ms for things that move or appear. */
    const val DURATION_PRESS = 120
    const val DURATION_MOVE = 200
    val Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

/**
 * Maps the tokens onto Material roles, as the design system's Android notes say: accent to
 * primary, on-accent to onPrimary. Every container role is surface-1 (cards, inputs, menus,
 * dialogs), so Material components come out flat and warm without per-call overrides.
 */
private fun PersonalStyleColors.toColorScheme(dark: Boolean, inverse: PersonalStyleColors): ColorScheme =
    if (dark) {
        darkColorScheme(
            primary = accent, onPrimary = onAccent, primaryContainer = accentSoft, onPrimaryContainer = ink,
            inversePrimary = inverse.accentText,
            secondary = glacier, onSecondary = surface1, secondaryContainer = glacierSoft, onSecondaryContainer = ink,
            tertiary = glacier, onTertiary = surface1, tertiaryContainer = glacierSoft, onTertiaryContainer = ink,
            background = surface0, onBackground = ink, surface = surface0, onSurface = ink,
            surfaceVariant = surface2, onSurfaceVariant = inkMuted,
            surfaceTint = Color.Transparent, // no tonal tinting: hairlines before shadows
            inverseSurface = ink, inverseOnSurface = surface0,
            error = danger, onError = onDanger, errorContainer = dangerSoft, onErrorContainer = ink,
            outline = lineStrong, outlineVariant = line, scrim = overlay,
            surfaceBright = surface1, surfaceDim = surface2,
            surfaceContainerLowest = surface1, surfaceContainerLow = surface1, surfaceContainer = surface1,
            surfaceContainerHigh = surface1, surfaceContainerHighest = surface2,
        )
    } else {
        lightColorScheme(
            primary = accent, onPrimary = onAccent, primaryContainer = accentSoft, onPrimaryContainer = ink,
            inversePrimary = inverse.accentText,
            secondary = glacier, onSecondary = surface1, secondaryContainer = glacierSoft, onSecondaryContainer = ink,
            tertiary = glacier, onTertiary = surface1, tertiaryContainer = glacierSoft, onTertiaryContainer = ink,
            background = surface0, onBackground = ink, surface = surface0, onSurface = ink,
            surfaceVariant = surface2, onSurfaceVariant = inkMuted,
            surfaceTint = Color.Transparent,
            inverseSurface = ink, inverseOnSurface = surface0,
            error = danger, onError = onDanger, errorContainer = dangerSoft, onErrorContainer = ink,
            outline = lineStrong, outlineVariant = line, scrim = overlay,
            surfaceBright = surface1, surfaceDim = surface2,
            surfaceContainerLowest = surface1, surfaceContainerLow = surface1, surfaceContainer = surface1,
            surfaceContainerHigh = surface1, surfaceContainerHighest = surface2,
        )
    }

private val LightColorScheme = PersonalStyleLight.toColorScheme(dark = false, inverse = PersonalStyleDark)
private val DarkColorScheme = PersonalStyleDark.toColorScheme(dark = true, inverse = PersonalStyleLight)

/**
 * The app theme. It follows the system light/dark setting. Dynamic (wallpaper) color is not
 * used: the app keeps its own palette, like every app in the Personal Style family.
 */
@Composable
fun RemindMeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) PersonalStyleDark else PersonalStyleLight
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes
    ) {
        CompositionLocalProvider(
            LocalPersonalStyleColors provides colors,
            // Text selection is glacier-soft, with glacier handles.
            LocalTextSelectionColors provides TextSelectionColors(
                handleColor = colors.glacier,
                backgroundColor = colors.glacierSoft
            ),
            content = content
        )
    }
}

