package com.locallifeadvisor.app.domain.calendar

data class CalendarEventRef(
    val id: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val isAllDay: Boolean,
)

interface CalendarEventsProvider {
    suspend fun eventsBetween(startInclusive: Long, endExclusive: Long): List<CalendarEventRef>
}
