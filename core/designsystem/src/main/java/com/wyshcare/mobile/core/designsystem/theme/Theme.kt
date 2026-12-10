package com.wyshcare.mobile.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Placeholder palette. Replace with WyshCare brand colours when they are provided.
private val LightColors = lightColorScheme(
    primary = Color(0xFF00677F),
    secondary = Color(0xFF4B6269),
    tertiary = Color(0xFF575C7E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5CD5FB),
    secondary = Color(0xFFB2CAD3),
    tertiary = Color(0xFFBFC4EB),
)

/**
 * Root theme for WyshCare Mobile.
 *
 * @param dynamicColor use Material You colours on Android 12+ (API 31+). Off by default so the
 * brand palette is used consistently.
 */
@Composable
fun WyshCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
