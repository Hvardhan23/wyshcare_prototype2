package com.wyshcare.mobile.core.model

/**
 * The kinds of vital/activity data the app can store and display.
 *
 * A type being listed here does NOT mean a device can measure it. What a connected device can
 * actually provide is declared by its verified device profile (Phase 2). The UI must never imply
 * a capability the connected hardware does not have.
 *
 * Blood pressure is intentionally absent: it is only added if validated blood-pressure
 * measurement hardware is introduced. The MAX30102 optical sensor does not measure it.
 *
 * Values are always stored in the [canonicalUnit]; conversion happens only for display.
 */
enum class VitalType(val canonicalUnit: VitalUnit) {
    HEART_RATE(VitalUnit.BEATS_PER_MINUTE),
    SPO2(VitalUnit.PERCENT),

    /** Body temperature. Requires a dedicated, validated body-temperature sensor. */
    BODY_TEMPERATURE(VitalUnit.DEGREES_CELSIUS),

    /** Activity expressed as a step count. Requires a motion sensor on the device. */
    STEPS(VitalUnit.STEPS),
}

enum class VitalUnit {
    BEATS_PER_MINUTE,
    PERCENT,
    DEGREES_CELSIUS,
    STEPS,
}
