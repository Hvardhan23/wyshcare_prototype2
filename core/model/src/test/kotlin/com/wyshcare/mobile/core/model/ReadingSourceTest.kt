package com.wyshcare.mobile.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingSourceTest {

    @Test
    fun `simulated source is flagged as simulated`() {
        assertTrue(ReadingSource.Simulated.isSimulated)
    }

    @Test
    fun `sensor source is not flagged as simulated`() {
        assertFalse(ReadingSource.Sensor(deviceId = "device-1").isSimulated)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `sensor source rejects blank device id`() {
        ReadingSource.Sensor(deviceId = " ")
    }
}
