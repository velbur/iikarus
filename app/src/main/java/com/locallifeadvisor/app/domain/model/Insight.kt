package com.locallifeadvisor.app.domain.model

data class Insight(
    val id: Long = 0,
    val title: String,
    val shortDescription: String,
    val explanation: String,
    val severity: InsightSeverity,
    val generatedAt: Long,
    val actionSuggestion: String,
    val ruleId: String,
    val dedupeKey: String,
)
