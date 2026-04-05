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

class BatteryDrainRule @Inject constructor() : InsightRule {
    override val ruleId: String = "battery_fast_drain"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val levels = context.events
            .filter { it.source == EventSources.Battery && it.type == EventTypes.BatteryLevelChanged }
            .sortedBy { it.timestamp }

        var worstDrop = 0
        val windowMs = 60 * 60 * 1000L
        for (i in levels.indices) {
            val startLevel = levels[i].value?.toInt() ?: continue
            val t0 = levels[i].timestamp
            for (j in i + 1 until levels.size) {
                if (levels[j].timestamp - t0 > windowMs) break
                val endLevel = levels[j].value?.toInt() ?: continue
                val drop = startLevel - endLevel
                if (drop > worstDrop) worstDrop = drop
            }
        }

        if (worstDrop < InsightRuleThresholds.BATTERY_DROP_PER_HOUR) return emptyList()

        val dayKey = dayStart(context)
        return listOf(
            Insight(
                title = "Fast battery drain",
                shortDescription = "Charge dropped sharply within about an hour.",
                explanation = "Local battery samples suggest roughly a $worstDrop% drop within ~1 hour (approximate). That may point to background work or radios.",
                severity = InsightSeverity.Low,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Review battery usage in system settings and restrict background for heavy apps.",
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
