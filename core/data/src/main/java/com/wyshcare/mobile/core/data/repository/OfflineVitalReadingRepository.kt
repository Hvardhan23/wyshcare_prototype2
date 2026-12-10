package com.wyshcare.mobile.core.data.repository

import com.wyshcare.mobile.core.data.mapper.toDomainOrNull
import com.wyshcare.mobile.core.data.mapper.toEntity
import com.wyshcare.mobile.core.database.dao.VitalReadingDao
import com.wyshcare.mobile.core.domain.repository.VitalReadingRepository
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class OfflineVitalReadingRepository @Inject constructor(
    private val dao: VitalReadingDao,
) : VitalReadingRepository {

    override fun observeLatestReadings(): Flow<Map<VitalType, VitalReading>> =
        dao.observeLatestPerType().map { rows ->
            rows.mapNotNull { it.toDomainOrNull() }.associateBy { it.type }
        }

    override fun observeReadings(type: VitalType?, limit: Int): Flow<List<VitalReading>> {
        val rows = if (type == null) dao.observeAll(limit) else dao.observeByType(type.name, limit)
        return rows.map { list -> list.mapNotNull { it.toDomainOrNull() } }
    }

    override suspend fun addReadings(readings: List<VitalReading>) {
        dao.insertAll(readings.map { it.toEntity() })
    }
}
