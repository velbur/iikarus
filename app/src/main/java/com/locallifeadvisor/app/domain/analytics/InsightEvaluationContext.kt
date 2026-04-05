package com.locallifeadvisor.app.domain.analytics

import com.locallifeadvisor.app.domain.model.DeviceEvent
import java.time.ZoneId

data class InsightEvaluationContext(
    val nowEpochMs: Long,
    val zoneId: ZoneId,
    val events: List<DeviceEvent>,
)
