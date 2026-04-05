package com.locallifeadvisor.app.domain.analytics

import com.locallifeadvisor.app.domain.model.Insight

interface InsightRule {
    val ruleId: String

    suspend fun evaluate(context: InsightEvaluationContext): List<Insight>
}
