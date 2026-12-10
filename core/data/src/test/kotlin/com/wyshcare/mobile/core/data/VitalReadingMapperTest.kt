package com.wyshcare.mobile.core.data

import com.wyshcare.mobile.core.data.mapper.toDomainOrNull
import com.wyshcare.mobile.core.data.mapper.toEntity
import com.wyshcare.mobile.core.database.entity.VitalReadingEntity
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class VitalReadingMapperTest {

    private val at = Instant.ofEpochMilli(1_765_360_800_000)

    @Test
    fun `sensor and simulated readings round-trip with their source`() {
        val sensor = VitalReading(VitalType.SPO2, 97.0, at, ReadingSource.Sensor("watch-1"), id = 3)
        val simulated = VitalReading(VitalType.HEART_RATE, 64.0, at, ReadingSource.Simulated, id = 4)

        assertEquals(sensor, sensor.toEntity().toDomainOrNull())
        assertEquals(simulated, simulated.toEntity().toDomainOrNull())
        assertEquals("SIMULATED", simulated.toEntity().source)
        assertNull(simulated.toEntity().deviceId)
    }

    private fun entity(type: String = "HEART_RATE", value: Double = 60.0, source: String = "SENSOR", deviceId: String? = "w1") =
        VitalReadingEntity(id = 1, type = type, value = value, recordedAtEpochMillis = 0, source = source, deviceId = deviceId)

    @Test
    fun `untrustworthy rows are skipped instead of shown`() {
        assertNull("unknown type", entity(type = "BLOOD_PRESSURE").toDomainOrNull())
        assertNull("unknown source", entity(source = "GUESS").toDomainOrNull())
        assertNull("sensor without device", entity(deviceId = null).toDomainOrNull())
        assertNull("impossible value", entity(type = "SPO2", value = 140.0).toDomainOrNull())
    }
}
