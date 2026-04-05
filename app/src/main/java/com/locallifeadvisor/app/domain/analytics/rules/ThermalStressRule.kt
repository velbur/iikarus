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

class ThermalStressRule @Inject constructor() : InsightRule {
    override val ruleId: String = "thermal_stress"

    override suspend fun evaluate(context: InsightEvaluationContext): List<Insight> {
        val thermalEvents = context.events.filter {
            it.source == EventSources.Battery &&
                it.type == EventTypes.BatteryThermalState &&
                it.metadataJson.contains("battery_intent")
        }
        val maxTemp = thermalEvents.maxOfOrNull { it.value?.toInt() ?: 0 } ?: 0
        if (maxTemp < InsightRuleThresholds.THERMAL_TEMP_TENTHS) return emptyList()

        val dayKey = dayStart(context)
        val celsius = maxTemp / 10.0
        return listOf(
            Insight(
                title = "Elevated device heat",
                shortDescription = "Periods with high device temperature.",
                explanation = "Battery sensor data shows about ${"%.1f".format(celsius)}°C. Sustained heat can stress the battery.",
                severity = InsightSeverity.Medium,
                generatedAt = context.nowEpochMs,
                actionSuggestion = "Remove the case while charging, close heavy games or camera sessions, and avoid direct sun.",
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
