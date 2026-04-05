package com.locallifeadvisor.app.data.collector

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.model.EventSources
import com.locallifeadvisor.app.domain.model.EventTypes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsCollector @Inject constructor(
    @ApplicationContext private val context: Context,
) : SignalCollector {

    private val usageStatsManager: UsageStatsManager?
        get() = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    override suspend fun isPermissionGranted(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun collect(fromEpochMs: Long, toEpochMs: Long): List<DeviceEvent> {
        if (!isPermissionGranted()) return emptyList()
        val usm = usageStatsManager ?: return emptyList()
        val now = System.currentTimeMillis()
        val end = minOf(toEpochMs, now)

        val out = mutableListOf<DeviceEvent>()

        val events = usm.queryEvents(fromEpochMs, end)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED && event.packageName != null) {
                out += DeviceEvent(
                    timestamp = event.timeStamp,
                    source = EventSources.Usage,
                    type = EventTypes.AppOpened,
                    appPackage = event.packageName,
                    value = null,
                    metadataJson = "{}",
                )
            }
        }

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, fromEpochMs, end) ?: emptyList()
        for (s in stats) {
            val pkg = s.packageName ?: continue
            val ms = s.totalTimeInForeground
            if (ms <= 0L) continue
            out += DeviceEvent(
                timestamp = end,
                source = EventSources.Usage,
                type = EventTypes.SessionDuration,
                appPackage = pkg,
                value = ms.toDouble(),
                metadataJson = "{\"windowStart\":$fromEpochMs,\"windowEnd\":$end}",
            )
        }

        return out
    }
}
