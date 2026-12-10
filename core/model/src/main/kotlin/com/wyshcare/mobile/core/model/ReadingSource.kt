package com.wyshcare.mobile.core.model

/**
 * Where a reading came from.
 *
 * Every health reading stored or displayed by WyshCare Mobile MUST carry a [ReadingSource].
 * The UI is required to visibly label any reading whose source is [Simulated] so that
 * simulated data can never be mistaken for a real sensor measurement.
 */
sealed interface ReadingSource {

    /** True when the value did not come from a physical sensor. */
    val isSimulated: Boolean

    /**
     * A value received from a physical device over BLE.
     *
     * @property deviceId stable identifier of the paired device that produced the value.
     */
    data class Sensor(val deviceId: String) : ReadingSource {
        init {
            require(deviceId.isNotBlank()) { "deviceId must not be blank" }
        }

        override val isSimulated: Boolean = false
    }

    /**
     * A value generated in software for development, demos or tests.
     * Never presented as a measurement and only available in debug builds.
     */
    data object Simulated : ReadingSource {
        override val isSimulated: Boolean = true
    }
}
