package com.locallifeadvisor.app.domain.model

data class DailySummary(
    val dayStartEpochMs: Long,
    val totalScreenTimeMs: Long,
    /** package -> foreground ms */
    val topApps: List<Pair<String, Long>>,
    val notificationCount: Int,
    val batterySampleCount: Int,
    val lastUpdatedEpochMs: Long,
)
