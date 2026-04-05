package com.locallifeadvisor.app.domain.repository

import com.locallifeadvisor.app.domain.model.DailySummary
import kotlinx.coroutines.flow.Flow

interface SummaryRepository {
    fun observeLatestSummary(): Flow<DailySummary?>
    suspend fun upsertSummary(summary: DailySummary)
    suspend fun deleteAll()
}
