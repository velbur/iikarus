package com.locallifeadvisor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.locallifeadvisor.app.data.local.entity.DailySummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailySummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(summary: DailySummaryEntity)

    @Query("SELECT * FROM daily_summaries ORDER BY dayStartEpochMs DESC LIMIT 1")
    fun observeLatest(): Flow<DailySummaryEntity?>

    @Query("DELETE FROM daily_summaries")
    suspend fun deleteAll()
}
