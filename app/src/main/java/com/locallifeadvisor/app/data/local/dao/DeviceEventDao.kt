package com.locallifeadvisor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.locallifeadvisor.app.data.local.entity.DeviceEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<DeviceEventEntity>)

    @Query(
        "SELECT * FROM device_events WHERE timestamp >= :startInclusive AND timestamp < :endExclusive ORDER BY timestamp DESC",
    )
    fun observeBetween(startInclusive: Long, endExclusive: Long): Flow<List<DeviceEventEntity>>

    @Query(
        "SELECT * FROM device_events WHERE timestamp >= :startInclusive AND timestamp < :endExclusive ORDER BY timestamp DESC",
    )
    suspend fun getBetween(startInclusive: Long, endExclusive: Long): List<DeviceEventEntity>

    @Query(
        "SELECT COUNT(*) FROM device_events WHERE timestamp >= :startInclusive AND timestamp < :endExclusive",
    )
    suspend fun countBetween(startInclusive: Long, endExclusive: Long): Int

    @Query("DELETE FROM device_events")
    suspend fun deleteAll()
}
