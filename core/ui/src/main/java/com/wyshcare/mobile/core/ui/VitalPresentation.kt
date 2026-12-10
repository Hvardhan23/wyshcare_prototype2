package com.wyshcare.mobile.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalType

@get:StringRes
val VitalType.labelRes: Int
    get() = when (this) {
        VitalType.HEART_RATE -> R.string.ui_vital_heart_rate
        VitalType.SPO2 -> R.string.ui_vital_spo2
        VitalType.BODY_TEMPERATURE -> R.string.ui_vital_body_temperature
        VitalType.STEPS -> R.string.ui_vital_steps
    }

/** Shorter label for tight spaces such as filter chips. */
@get:StringRes
val VitalType.shortLabelRes: Int
    get() = if (this == VitalType.SPO2) R.string.ui_vital_spo2_short else labelRes

@get:DrawableRes
val VitalType.iconRes: Int
    get() = when (this) {
        VitalType.HEART_RATE -> WyshCareIcons.Heart
        VitalType.SPO2 -> WyshCareIcons.Drop
        VitalType.BODY_TEMPERATURE -> WyshCareIcons.Thermometer
        VitalType.STEPS -> WyshCareIcons.Walk
    }

/** Category colour used for identification only; it never encodes normal/abnormal. */
val VitalType.accentColor: Color
    @Composable @ReadOnlyComposable
    get() = when (this) {
        VitalType.HEART_RATE -> WyshCareTheme.colors.heart
        VitalType.SPO2 -> WyshCareTheme.colors.oxygen
        VitalType.BODY_TEMPERATURE -> WyshCareTheme.colors.temperature
        VitalType.STEPS -> WyshCareTheme.colors.activity
    }

@StringRes
fun VitalType.unitRes(temperatureUnit: TemperatureUnit): Int = when (this) {
    VitalType.HEART_RATE -> R.string.ui_unit_bpm
    VitalType.SPO2 -> R.string.ui_unit_percent
    VitalType.BODY_TEMPERATURE -> when (temperatureUnit) {
        TemperatureUnit.CELSIUS -> R.string.ui_unit_celsius
        TemperatureUnit.FAHRENHEIT -> R.string.ui_unit_fahrenheit
    }
    VitalType.STEPS -> R.string.ui_unit_steps
}
