package com.locallifeadvisor.app.data.summary

import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.EventSources
import com.locallifeadvisor.app.domain.model.EventTypes
import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.domain.repository.SummaryRepository
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailySummaryBuilder @Inject constructor(
    private val eventRepository: EventRepository,
    private val summaryRepository: SummaryRepository,
) {
    suspend fun rebuildForLocalDay(zoneId: ZoneId = ZoneId.systemDefault()) {
        val now = System.currentTimeMillis()
        val zdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(now), zoneId)
        val dayStart = zdt.toLocalDate().atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEnd = dayStart + 24L * 60 * 60 * 1000

        val events = eventRepository.getEventsBetween(dayStart, dayEnd)

        val sessionEvents = events.filter {
            it.source == EventSources.Usage && it.type == EventTypes.SessionDuration
        }
        val totalScreenTimeMs = sessionEvents.sumOf { it.value?.toLong() ?: 0L }
        val byPkg = sessionEvents
            .mapNotNull { e -> e.appPackage?.let { pkg -> pkg to (e.value?.toLong() ?: 0L) } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, v) -> v.sum() }
        val topApps = byPkg.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        val notificationCount = events.count {
            it.source == EventSources.Notifications && it.type == EventTypes.NotificationPosted
        }
        val batterySampleCount = events.count { it.source == EventSources.Battery }

        val summary = DailySummary(
            dayStartEpochMs = dayStart,
            totalScreenTimeMs = totalScreenTimeMs,
            topApps = topApps,
            notificationCount = notificationCount,
            batterySampleCount = batterySampleCount,
            lastUpdatedEpochMs = now,
        )
        summaryRepository.upsertSummary(summary)
    }
}
