package com.wyshcare.mobile.ui

import com.wyshcare.mobile.core.model.ThemeMode

/** Resolves the user's theme choice to dark or light. */
fun shouldUseDarkTheme(themeMode: ThemeMode, systemInDarkTheme: Boolean): Boolean = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> systemInDarkTheme
}
