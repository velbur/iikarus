package com.locallifeadvisor.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "insights",
    indices = [
        Index(value = ["dedupeKey"], unique = true),
        Index("generatedAt"),
    ],
)
data class InsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val shortDescription: String,
    val explanation: String,
    val severity: Int,
    val generatedAt: Long,
    val actionSuggestion: String,
    val ruleId: String,
    val dedupeKey: String,
)
