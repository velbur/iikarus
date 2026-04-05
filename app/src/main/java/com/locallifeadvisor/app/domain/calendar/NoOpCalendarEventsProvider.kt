package com.locallifeadvisor.app.domain.calendar

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoOpCalendarEventsProvider @Inject constructor() : CalendarEventsProvider {
    override suspend fun eventsBetween(startInclusive: Long, endExclusive: Long): List<CalendarEventRef> =
        emptyList()
}
