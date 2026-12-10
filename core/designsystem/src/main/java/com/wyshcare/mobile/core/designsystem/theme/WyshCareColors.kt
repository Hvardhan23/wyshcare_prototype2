package com.wyshcare.mobile.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colours that Material 3's ColorScheme has no slot for. */
@Immutable
data class WyshCareColors(
    val heart: Color,
    val oxygen: Color,
    val temperature: Color,
    val activity: Color,
    val simulated: Color,
    val simulatedContainer: Color,
    val warning: Color,
    val success: Color,
    val cardBorder: Color,
)

internal val DarkWyshCareColors = WyshCareColors(
    heart = HeartDark,
    oxygen = OxygenDark,
    temperature = TemperatureDark,
    activity = ActivityDark,
    simulated = SimulatedDark,
    simulatedContainer = SimulatedContainerDark,
    warning = WarningDark,
    success = SuccessDark,
    cardBorder = Ink700,
)

internal val LightWyshCareColors = WyshCareColors(
    heart = HeartLight,
    oxygen = OxygenLight,
    temperature = TemperatureLight,
    activity = ActivityLight,
    simulated = SimulatedLight,
    simulatedContainer = SimulatedContainerLight,
    warning = WarningLight,
    success = SuccessLight,
    cardBorder = Snow200,
)

internal val LocalWyshCareColors = staticCompositionLocalOf { DarkWyshCareColors }
