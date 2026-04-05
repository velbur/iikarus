package com.locallifeadvisor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.locallifeadvisor.app.data.local.entity.InsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InsightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(insights: List<InsightEntity>)

    @Query(
        "SELECT * FROM insights WHERE generatedAt >= :startInclusive AND generatedAt < :endExclusive ORDER BY generatedAt DESC",
    )
    fun observeBetween(startInclusive: Long, endExclusive: Long): Flow<List<InsightEntity>>

    @Query("SELECT * FROM insights WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): InsightEntity?

    @Query("DELETE FROM insights WHERE generatedAt >= :dayStart AND generatedAt < :dayEnd")
    suspend fun deleteGeneratedOnDay(dayStart: Long, dayEnd: Long)

    @Query("DELETE FROM insights")
    suspend fun deleteAll()
}
