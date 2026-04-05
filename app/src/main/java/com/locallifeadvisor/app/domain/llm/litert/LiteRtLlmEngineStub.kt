package com.locallifeadvisor.app.domain.llm.litert

import com.locallifeadvisor.app.domain.llm.LocalLlmEngine
import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.Insight
import javax.inject.Inject

/**
 * Extension point for a future LiteRT-LM integration.
 * Does not pull LiteRT artifacts in the MVP — replace method bodies with real inference when ready.
 */
class LiteRtLlmEngineStub @Inject constructor() : LocalLlmEngine {
    override suspend fun summarizeDailyContext(summary: DailySummary): String {
        throw NotImplementedError("Wire up LiteRT-LM and implement summarizeDailyContext")
    }

    override suspend fun explainInsight(insight: Insight): String {
        throw NotImplementedError("Wire up LiteRT-LM and implement explainInsight")
    }

    override suspend fun generateAdvice(topic: String): String {
        throw NotImplementedError("Wire up LiteRT-LM and implement generateAdvice")
    }
}
