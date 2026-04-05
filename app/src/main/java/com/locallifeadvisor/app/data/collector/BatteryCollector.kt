package com.locallifeadvisor.app.data.collector

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.model.EventSources
import com.locallifeadvisor.app.domain.model.EventTypes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryCollector @Inject constructor(
    @ApplicationContext private val context: Context,
) : SignalCollector {

    override suspend fun isPermissionGranted(): Boolean = true

    override suspend fun collect(fromEpochMs: Long, toEpochMs: Long): List<DeviceEvent> {
        val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = context.registerReceiver(null, ifilter)
        if (batteryStatus == null) return emptyList()

        val now = System.currentTimeMillis()
        val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val pct = if (level >= 0 && scale > 0) (100f * level / scale).toDouble() else null

        val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val tempTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)

        val out = mutableListOf<DeviceEvent>()
        if (pct != null) {
            out += DeviceEvent(
                timestamp = now,
                source = EventSources.Battery,
                type = EventTypes.BatteryLevelChanged,
                appPackage = null,
                value = pct,
                metadataJson = "{\"rawLevel\":$level,\"scale\":$scale}",
            )
        }
        out += DeviceEvent(
            timestamp = now,
            source = EventSources.Battery,
            type = EventTypes.BatteryChargingState,
            appPackage = null,
            value = if (charging) 1.0 else 0.0,
            metadataJson = "{\"status\":$status}",
        )
        if (tempTenths != Int.MIN_VALUE) {
            out += DeviceEvent(
                timestamp = now,
                source = EventSources.Battery,
                type = EventTypes.BatteryThermalState,
                appPackage = null,
                value = tempTenths.toDouble(),
                metadataJson = "{\"source\":\"battery_intent\"}",
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val thermal = pm.currentThermalStatus
            out += DeviceEvent(
                timestamp = now,
                source = EventSources.Battery,
                type = EventTypes.BatteryThermalState,
                appPackage = null,
                value = thermal.toDouble(),
                metadataJson = "{\"source\":\"power_manager_thermal\"}",
            )
        }

        return out
    }
}
