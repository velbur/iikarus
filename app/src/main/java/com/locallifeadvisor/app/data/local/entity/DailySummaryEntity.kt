package com.locallifeadvisor.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_summaries")
data class DailySummaryEntity(
    @PrimaryKey val dayStartEpochMs: Long,
    val totalScreenTimeMs: Long,
    val topAppsJson: String,
    val notificationCount: Int,
    val batterySampleCount: Int,
    val lastUpdatedEpochMs: Long,
)
