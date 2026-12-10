package com.wyshcare.mobile.core.model

/** User-level settings stored on the device. */
data class UserPreferences(
    val displayName: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
) {
    companion object {
        const val MAX_DISPLAY_NAME_LENGTH = 40
    }
}

/** App colour theme. The app is dark-first; light and system-following themes are supported. */
enum class ThemeMode { DARK, LIGHT, SYSTEM }

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT,
    ;

    /** Converts a value in degrees Celsius (the canonical storage unit) to this unit. */
    fun fromCelsius(celsius: Double): Double = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }
}
