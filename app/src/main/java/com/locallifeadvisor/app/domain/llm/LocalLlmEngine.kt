package com.locallifeadvisor.app.domain.llm

import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.Insight

interface LocalLlmEngine {
    suspend fun summarizeDailyContext(summary: DailySummary): String

    suspend fun explainInsight(insight: Insight): String

    suspend fun generateAdvice(topic: String): String
}
