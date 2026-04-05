package com.locallifeadvisor.app.domain.repository

import com.locallifeadvisor.app.domain.model.DeviceEvent
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    suspend fun insertEvents(events: List<DeviceEvent>)
    fun observeEventsBetween(startInclusive: Long, endExclusive: Long): Flow<List<DeviceEvent>>
    suspend fun getEventsBetween(startInclusive: Long, endExclusive: Long): List<DeviceEvent>
    suspend fun countEventsBetween(startInclusive: Long, endExclusive: Long): Int
    suspend fun deleteAll()
}
