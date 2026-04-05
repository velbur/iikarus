package com.locallifeadvisor.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "device_events",
    indices = [
        Index("timestamp"),
        Index(value = ["source", "type"]),
    ],
)
data class DeviceEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val source: String,
    val type: String,
    val appPackage: String?,
    val value: Double?,
    val metadataJson: String,
)
