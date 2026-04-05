package com.locallifeadvisor.app.data.local

import com.locallifeadvisor.app.data.local.entity.DailySummaryEntity
import com.locallifeadvisor.app.data.local.entity.DeviceEventEntity
import com.locallifeadvisor.app.data.local.entity.InsightEntity
import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.model.InsightSeverity

fun DeviceEventEntity.toDomain() = DeviceEvent(
    id = id,
    timestamp = timestamp,
    source = source,
    type = type,
    appPackage = appPackage,
    value = value,
    metadataJson = metadataJson,
)

fun DeviceEvent.toEntity() = DeviceEventEntity(
    id = id,
    timestamp = timestamp,
    source = source,
    type = type,
    appPackage = appPackage,
    value = value,
    metadataJson = metadataJson,
)

fun InsightEntity.toDomain() = Insight(
    id = id,
    title = title,
    shortDescription = shortDescription,
    explanation = explanation,
    severity = InsightSeverity.entries[severity.coerceIn(0, InsightSeverity.entries.lastIndex)],
    generatedAt = generatedAt,
    actionSuggestion = actionSuggestion,
    ruleId = ruleId,
    dedupeKey = dedupeKey,
)

fun Insight.toEntity() = InsightEntity(
    id = id,
    title = title,
    shortDescription = shortDescription,
    explanation = explanation,
    severity = severity.ordinal,
    generatedAt = generatedAt,
    actionSuggestion = actionSuggestion,
    ruleId = ruleId,
    dedupeKey = dedupeKey,
)

fun DailySummaryEntity.toDomain() = DailySummary(
    dayStartEpochMs = dayStartEpochMs,
    totalScreenTimeMs = totalScreenTimeMs,
    topApps = parseTopAppsJson(topAppsJson),
    notificationCount = notificationCount,
    batterySampleCount = batterySampleCount,
    lastUpdatedEpochMs = lastUpdatedEpochMs,
)

fun DailySummary.toEntity() = DailySummaryEntity(
    dayStartEpochMs = dayStartEpochMs,
    totalScreenTimeMs = totalScreenTimeMs,
    topAppsJson = topAppsToJson(topApps),
    notificationCount = notificationCount,
    batterySampleCount = batterySampleCount,
    lastUpdatedEpochMs = lastUpdatedEpochMs,
)

private fun topAppsToJson(apps: List<Pair<String, Long>>): String =
    apps.joinToString("|") { "${it.first}\u001f${it.second}" }

private fun parseTopAppsJson(raw: String): List<Pair<String, Long>> {
    if (raw.isBlank()) return emptyList()
    return raw.split("|").mapNotNull { part ->
        val idx = part.indexOf('\u001f')
        if (idx <= 0) return@mapNotNull null
        val pkg = part.substring(0, idx)
        val ms = part.substring(idx + 1).toLongOrNull() ?: return@mapNotNull null
        pkg to ms
    }
}
