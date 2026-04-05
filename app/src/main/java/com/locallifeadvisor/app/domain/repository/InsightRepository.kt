package com.locallifeadvisor.app.domain.repository

import com.locallifeadvisor.app.domain.model.Insight
import kotlinx.coroutines.flow.Flow

interface InsightRepository {
    fun observeInsightsBetween(startInclusive: Long, endExclusive: Long): Flow<List<Insight>>
    suspend fun getInsightById(id: Long): Insight?
    suspend fun replaceInsightsForDay(dayStartEpochMs: Long, insights: List<Insight>)
    suspend fun deleteAll()
}
