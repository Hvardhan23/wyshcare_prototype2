package com.wyshcare.mobile.core.model

import java.time.Instant

/**
 * A single stored value of a [VitalType], in the type's canonical unit.
 *
 * Validation here only rejects physically impossible values (for example SpO2 above 100 %).
 * It is NOT a clinical plausibility check and makes no statement about whether a value is normal.
 *
 * @property id database id; 0 for readings that have not been stored yet.
 * @property source where the value came from; simulated values must be labelled in the UI.
 */
data class VitalReading(
    val type: VitalType,
    val value: Double,
    val recordedAt: Instant,
    val source: ReadingSource,
    val id: Long = 0,
) {
    init {
        require(value.isFinite()) { "value must be a finite number" }
        when (type) {
            VitalType.HEART_RATE -> require(value >= 0) { "heart rate cannot be negative" }
            VitalType.SPO2 -> require(value in 0.0..100.0) { "SpO2 must be within 0–100 %" }
            VitalType.BODY_TEMPERATURE -> Unit
            VitalType.STEPS -> require(value >= 0 && value % 1.0 == 0.0) {
                "steps must be a non-negative whole number"
            }
        }
    }

    val isSimulated: Boolean get() = source.isSimulated
}
