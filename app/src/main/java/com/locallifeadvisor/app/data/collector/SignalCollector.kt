package com.locallifeadvisor.app.data.collector

import com.locallifeadvisor.app.domain.model.DeviceEvent

interface SignalCollector {
    suspend fun isPermissionGranted(): Boolean
    suspend fun collect(fromEpochMs: Long, toEpochMs: Long): List<DeviceEvent>
}
