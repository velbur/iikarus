package com.locallifeadvisor.app.domain.model

data class DeviceEvent(
    val id: Long = 0,
    val timestamp: Long,
    val source: String,
    val type: String,
    val appPackage: String?,
    val value: Double?,
    val metadataJson: String,
)
