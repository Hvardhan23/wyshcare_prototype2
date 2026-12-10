package com.wyshcare.mobile.core.model

import java.time.Instant

/**
 * A watch the user has paired with the app.
 *
 * @property id stable identifier assigned when pairing (format defined with the BLE layer in Phase 2).
 */
data class Device(
    val id: String,
    val name: String,
    val pairedAt: Instant,
    val lastConnectedAt: Instant? = null,
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
    }
}
