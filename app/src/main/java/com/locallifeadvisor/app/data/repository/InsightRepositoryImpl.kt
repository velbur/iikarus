package com.locallifeadvisor.app.data.repository

import androidx.room.withTransaction
import com.locallifeadvisor.app.data.local.AppDatabase
import com.locallifeadvisor.app.data.local.dao.InsightDao
import com.locallifeadvisor.app.data.local.toDomain
import com.locallifeadvisor.app.data.local.toEntity
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.repository.InsightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InsightRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val dao: InsightDao,
) : InsightRepository {
    override fun observeInsightsBetween(startInclusive: Long, endExclusive: Long): Flow<List<Insight>> =
        dao.observeBetween(startInclusive, endExclusive).map { list -> list.map { it.toDomain() } }

    override suspend fun getInsightById(id: Long): Insight? =
        dao.getById(id)?.toDomain()

    override suspend fun replaceInsightsForDay(dayStartEpochMs: Long, insights: List<Insight>) {
        val dayEnd = dayStartEpochMs + 24L * 60 * 60 * 1000
        db.withTransaction {
            dao.deleteGeneratedOnDay(dayStartEpochMs, dayEnd)
            if (insights.isNotEmpty()) {
                dao.upsertAll(insights.map { it.toEntity() })
            }
        }
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }
}
