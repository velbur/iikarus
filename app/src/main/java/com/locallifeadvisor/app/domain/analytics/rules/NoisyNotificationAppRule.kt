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

class NoisyNotificationAppRule @Inject constructor() : InsightRule {
    override val ruleId: String = "noisy_notification_low_usage"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val notifByPkg = context.events
            .filter { it.source == EventSources.Notifications && it.type == EventTypes.NotificationPosted }
            .mapNotNull { it.appPackage }
            .groupingBy { it }
            .eachCount()

        val usageByPkg = context.events
            .filter { it.source == EventSources.Usage && it.type == EventTypes.SessionDuration }
            .groupBy { it.appPackage }
            .mapValues { (_, list) ->
                list.sumOf { it.value?.toLong() ?: 0L }
            }

        val candidate = notifByPkg.entries.firstOrNull { (pkg, count) ->
            count >= InsightRuleThresholds.NOTIFICATION_HIGH &&
                (usageByPkg[pkg] ?: 0L) < InsightRuleThresholds.NOTIFICATION_LOW_USAGE_MS
        } ?: return emptyList()

        val dayKey = dayStart(context)
        val label = candidate.key
        return listOf(
            Insight(
                title = "Noisy app, low engagement",
                shortDescription = "Many notifications from an app you barely open.",
                explanation = "Package \"$label\" posted ${candidate.value} notifications this week with very little in-app time. Consider tightening notification channels.",
                severity = InsightSeverity.Medium,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Open that app’s notification settings and mute non-essential channels.",
                ruleId = ruleId,
                dedupeKey = "$ruleId|$dayKey|$label",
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
