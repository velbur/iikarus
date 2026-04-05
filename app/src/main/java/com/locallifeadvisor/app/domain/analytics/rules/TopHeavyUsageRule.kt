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

class TopHeavyUsageRule @Inject constructor() : InsightRule {
    override val ruleId: String = "top_apps_concentration"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val durations = context.events
            .filter { it.source == EventSources.Usage && it.type == EventTypes.SessionDuration }
            .groupBy { it.appPackage }
            .mapNotNull { (pkg, list) ->
                val total = list.sumOf { it.value?.toLong() ?: 0L }
                if (pkg != null && total > 0) pkg to total else null
            }
            .sortedByDescending { it.second }

        if (durations.size < 2) return emptyList()

        val totalMs = durations.sumOf { it.second }
        if (totalMs <= 0) return emptyList()

        val top3 = durations.take(3).sumOf { it.second }
        val share = top3.toDouble() / totalMs.toDouble()
        if (share < InsightRuleThresholds.TOP_APPS_SHARE_PERCENT) return emptyList()

        val names = durations.take(3).joinToString { it.first }
        val dayKey = dayStart(context)
        return listOf(
            Insight(
                title = "Screen time clustered in a few apps",
                shortDescription = "Most usage lands in two or three apps.",
                explanation = "Over the last 7 days about ${(share * 100).toInt()}% of foreground time is in: $names. Fine if intentional, but it can narrow attention.",
                severity = InsightSeverity.Info,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Try scheduling short windows for those apps so the rest of the day feels more open.",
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
