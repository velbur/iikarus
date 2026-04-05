package com.locallifeadvisor.app.data.repository

import com.locallifeadvisor.app.data.local.dao.DeviceEventDao
import com.locallifeadvisor.app.data.local.toDomain
import com.locallifeadvisor.app.data.local.toEntity
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val dao: DeviceEventDao,
) : EventRepository {
    override suspend fun insertEvents(events: List<DeviceEvent>) {
        if (events.isEmpty()) return
        dao.insertAll(events.map { it.toEntity() })
    }

    override fun observeEventsBetween(startInclusive: Long, endExclusive: Long): Flow<List<DeviceEvent>> =
        dao.observeBetween(startInclusive, endExclusive).map { list -> list.map { it.toDomain() } }

    override suspend fun getEventsBetween(startInclusive: Long, endExclusive: Long): List<DeviceEvent> =
        dao.getBetween(startInclusive, endExclusive).map { it.toDomain() }

    override suspend fun countEventsBetween(startInclusive: Long, endExclusive: Long): Int =
        dao.countBetween(startInclusive, endExclusive)

    override suspend fun deleteAll() {
        dao.deleteAll()
    }
}
