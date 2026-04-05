package com.locallifeadvisor.app.domain.llm

import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.Insight
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockLocalLlmEngine @Inject constructor() : LocalLlmEngine {
    override suspend fun summarizeDailyContext(summary: DailySummary): String {
        val top = summary.topApps.take(3).joinToString { "${it.first}: ${it.second / 60_000} min" }
        return "Local summary (no model): screen time today ~${summary.totalScreenTimeMs / 60_000} min; " +
            "notifications: ${summary.notificationCount}. Top apps: $top."
    }

    override suspend fun explainInsight(insight: Insight): String {
        return "Local explanation (stub): ${insight.title}. ${insight.explanation} " +
            "Suggestion: ${insight.actionSuggestion}"
    }

    override suspend fun generateAdvice(topic: String): String {
        return "Local advice (stub) for \"$topic\": pick one small action for today and notice how it feels."
    }
}
