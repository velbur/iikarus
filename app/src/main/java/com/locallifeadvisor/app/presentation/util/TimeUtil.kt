package com.locallifeadvisor.app.presentation.util

import java.time.ZoneId
import java.time.ZonedDateTime

fun localDayRangeMillis(zoneId: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
    val now = ZonedDateTime.now(zoneId)
    val start = now.toLocalDate().atStartOfDay(zoneId).toInstant().toEpochMilli()
    val end = start + 24L * 60 * 60 * 1000
    return start to end
}
