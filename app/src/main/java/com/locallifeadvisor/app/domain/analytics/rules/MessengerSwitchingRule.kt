package com.locallifeadvisor.app.domain.analytics.rules

import com.locallifeadvisor.app.domain.analytics.AppHeuristics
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

class MessengerSwitchingRule @Inject constructor() : InsightRule {
    override val ruleId: String = "messenger_switching_morning"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val opens = context.events
            .filter {
                it.source == EventSources.Usage &&
                    it.type == EventTypes.AppOpened &&
                    it.appPackage != null &&
                    it.appPackage in AppHeuristics.messengerPackages
            }
            .sortedBy { it.timestamp }

        var switches = 0
        var prev: String? = null
        for (e in opens) {
            val pkg = e.appPackage ?: continue
            val hour = ZonedDateTime.ofInstant(Instant.ofEpochMilli(e.timestamp), context.zoneId).hour
            if (hour < InsightRuleThresholds.MORNING_START_HOUR || hour >= InsightRuleThresholds.MORNING_END_HOUR) {
                continue
            }
            if (prev != null && prev != pkg) switches++
            prev = pkg
        }

        if (switches < InsightRuleThresholds.MESSENGER_SWITCHES_MORNING) return emptyList()

        val dayKey = dayStart(context)
        return listOf(
            Insight(
                title = "Lots of messenger switching in the morning",
                shortDescription = "You hop between chat apps often before midday.",
                explanation = "In the last 7 days between 06:00–10:00 we saw about $switches switches across different messengers. That can fragment attention before deep work.",
                severity = InsightSeverity.Low,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Batch replies in one pass or defer non-urgent chats until later.",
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
