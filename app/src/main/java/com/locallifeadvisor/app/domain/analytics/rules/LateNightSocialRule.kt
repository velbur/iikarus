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

class LateNightSocialRule @Inject constructor() : InsightRule {
    override val ruleId: String = "late_night_social"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val opens = context.events.filter {
            it.source == EventSources.Usage &&
                it.type == EventTypes.AppOpened &&
                it.appPackage != null &&
                it.appPackage in AppHeuristics.socialPackages
        }
        val lateCount = opens.count { event ->
            val hour = ZonedDateTime.ofInstant(Instant.ofEpochMilli(event.timestamp), context.zoneId).hour
            hour >= InsightRuleThresholds.LATE_NIGHT_HOUR
        }
        if (lateCount < InsightRuleThresholds.LATE_NIGHT_SOCIAL_OPENS_PER_WEEK) return emptyList()

        val dayKey = dayStart(context)
        return listOf(
            Insight(
                title = "Late-night social opens",
                shortDescription = "You often opened social apps after 11pm in the last 7 days.",
                explanation = "We counted $lateCount opens of social-category apps after 23:00. That can delay sleep and add stimulation before bed.",
                severity = InsightSeverity.Medium,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Try Focus mode after 22:30 or move social shortcuts off your evening home screen.",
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
