package com.locallifeadvisor.app.domain.analytics.rules

import com.locallifeadvisor.app.domain.analytics.InsightEvaluationContext
import com.locallifeadvisor.app.domain.analytics.InsightRule
import com.locallifeadvisor.app.domain.analytics.InsightRuleThresholds
import com.locallifeadvisor.app.domain.model.EventSources
import com.locallifeadvisor.app.domain.model.EventTypes
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.model.InsightSeverity
import java.time.Instant
import java.time.ZonedDateTime
import javax.inject.Inject

class NightScreenTimeRule @Inject constructor() : InsightRule {
    override val ruleId: String = "night_screen_time"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val nightMs = context.events
            .filter { it.source == EventSources.Usage && it.type == EventTypes.SessionDuration }
            .filter { event ->
                val hour = ZonedDateTime.ofInstant(Instant.ofEpochMilli(event.timestamp), context.zoneId).hour
                hour >= InsightRuleThresholds.NIGHT_START_HOUR && hour < InsightRuleThresholds.NIGHT_END_HOUR
            }
            .sumOf { it.value?.toLong() ?: 0L }

        if (nightMs < InsightRuleThresholds.NIGHT_USAGE_MS) return emptyList()

        val dayKey = dayStart(context)
        val minutes = nightMs / 60_000
        return listOf(
            Insight(
                title = "Night-time screen use",
                shortDescription = "Meaningful screen time between midnight and 6am.",
                explanation = "In the last 7 days about $minutes minutes fall in the 00:00–06:00 window. That can affect sleep quality.",
                severity = InsightSeverity.Medium,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Schedule night mode, lower brightness, and keep the phone away from the bed.",
                ruleId = ruleId,
                dedupeKey = "$ruleId|$dayKey",
            ),
        )
    }

    private fun dayStart(context: InsightEvaluationContext): Long =
        ZonedDateTime.ofInstant(Instant.ofEpochMilli(context.nowEpochMs), context.zoneId)
            .toLocalDate()
            .atStartOfDay(context.zoneId)
            .toInstant()
            .toEpochMilli()
}
