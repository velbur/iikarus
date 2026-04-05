package com.locallifeadvisor.app.domain.analytics

import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.domain.repository.InsightRepository
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InsightEngine @Inject constructor(
    private val eventRepository: EventRepository,
    private val insightRepository: InsightRepository,
    private val rules: Set<@JvmSuppressWildcards InsightRule>,
) {
    suspend fun runEvaluation(zoneId: ZoneId = ZoneId.systemDefault()) {
        val now = System.currentTimeMillis()
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), zoneId)
        val dayStart = zdt.toLocalDate().atStartOfDay(zoneId).toInstant().toEpochMilli()
        val weekStart = dayStart - 7L * 24 * 60 * 60 * 1000

        val events = eventRepository.getEventsBetween(weekStart, now + 1)
        val context = InsightEvaluationContext(nowEpochMs = now, zoneId = zoneId, events = events)

        val insights = rules.flatMap { it.evaluate(context) }
        insightRepository.replaceInsightsForDay(dayStartEpochMs = dayStart, insights = insights)
    }
}
