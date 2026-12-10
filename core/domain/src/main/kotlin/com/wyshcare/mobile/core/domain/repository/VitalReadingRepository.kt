package com.wyshcare.mobile.core.domain.repository

import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.flow.Flow

/** Stored vital readings. Readings are only ever written by the BLE layer (Phase 2+) or tests. */
interface VitalReadingRepository {

    /** The most recent stored reading for each type that has at least one reading. */
    fun observeLatestReadings(): Flow<Map<VitalType, VitalReading>>

    /**
     * Stored readings, newest first.
     *
     * @param type only readings of this type, or all types when null.
     * @param limit maximum number of readings returned.
     */
    fun observeReadings(type: VitalType?, limit: Int): Flow<List<VitalReading>>

    suspend fun addReadings(readings: List<VitalReading>)
}
