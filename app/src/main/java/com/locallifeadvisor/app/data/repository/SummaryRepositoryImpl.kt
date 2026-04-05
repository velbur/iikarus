package com.locallifeadvisor.app.data.repository

import com.locallifeadvisor.app.data.local.dao.DailySummaryDao
import com.locallifeadvisor.app.data.local.toDomain
import com.locallifeadvisor.app.data.local.toEntity
import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.repository.SummaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepositoryImpl @Inject constructor(
    private val dao: DailySummaryDao,
) : SummaryRepository {
    override fun observeLatestSummary(): Flow<DailySummary?> =
        dao.observeLatest().map { it?.toDomain() }

    override suspend fun upsertSummary(summary: DailySummary) {
        dao.upsert(summary.toEntity())
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }
}
