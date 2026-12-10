package com.wyshcare.mobile.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Teal300,
    onPrimary = Teal950,
    primaryContainer = Teal800,
    onPrimaryContainer = Teal300,
    // Selected states (navigation, chips, segmented buttons) use the secondary slots, so they
    // carry the same teal brand accent as primary. Indigo is kept for tertiary accents only.
    secondary = Teal300,
    onSecondary = Teal950,
    secondaryContainer = Teal800,
    onSecondaryContainer = Teal300,
    tertiary = Indigo300,
    tertiaryContainer = Indigo900,
    onTertiaryContainer = Indigo300,
    background = Ink900,
    onBackground = Ink100,
    surface = Ink900,
    onSurface = Ink100,
    surfaceVariant = Ink750,
    onSurfaceVariant = Ink300,
    surfaceContainerLowest = Ink950,
    surfaceContainerLow = Ink850,
    surfaceContainer = Ink800,
    surfaceContainerHigh = Ink750,
    surfaceContainerHighest = Ink700,
    outline = Ink600,
    outlineVariant = Ink700,
    error = Coral300,
    onError = Ink950,
    errorContainer = Coral900,
    onErrorContainer = Coral300,
    inverseSurface = Ink100,
    inverseOnSurface = Ink900,
)

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Teal600,
    onPrimary = Snow50,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal950,
    secondary = Teal600,
    onSecondary = Snow50,
    secondaryContainer = Teal100,
    onSecondaryContainer = Teal950,
    tertiary = Indigo600,
    background = Snow50,
    onBackground = Slate900,
    surface = Snow50,
    onSurface = Slate900,
    surfaceVariant = Snow100,
    onSurfaceVariant = Slate600,
    surfaceContainerLowest = Snow50,
    surfaceContainerLow = Snow50,
    surfaceContainer = Snow100,
    surfaceContainerHigh = Snow200,
    surfaceContainerHighest = Slate300,
    outline = Slate300,
    outlineVariant = Snow200,
    error = Coral600,
    onError = Snow50,
)

private val LocalWyshCareSpacing = staticCompositionLocalOf { WyshCareSpacing() }

/**
 * Root theme. WyshCare is dark-first: [darkTheme] defaults to true. The user's choice
 * (dark / light / follow system) is resolved by the app and passed in here.
 */
@Composable
fun WyshCareTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalWyshCareColors provides if (darkTheme) DarkWyshCareColors else LightWyshCareColors,
        LocalWyshCareSpacing provides WyshCareSpacing(),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = WyshCareTypography,
            shapes = WyshCareShapes,
            content = content,
        )
    }
}

/** Access to WyshCare-specific tokens in addition to [MaterialTheme]. */
object WyshCareTheme {
    val colors: WyshCareColors
        @Composable @ReadOnlyComposable get() = LocalWyshCareColors.current

    val spacing: WyshCareSpacing
        @Composable @ReadOnlyComposable get() = LocalWyshCareSpacing.current
}
