package com.locallifeadvisor.app.data.collector

import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.model.EventSources
import com.locallifeadvisor.app.domain.model.EventTypes
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.json.JSONObject

class AdvisorNotificationListenerService : NotificationListenerService() {

    private var scope: CoroutineScope? = null
    private var entry: NotificationListenerEntryPoint? = null

    override fun onCreate() {
        super.onCreate()
        val ep = EntryPointAccessors.fromApplication(
            applicationContext,
            NotificationListenerEntryPoint::class.java,
        )
        entry = ep
        scope = ep.applicationScope()
    }

    override fun onDestroy() {
        entry = null
        scope = null
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val ep = entry ?: return
        val sc = scope ?: return
        val channelId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            sbn.notification.channelId
        } else {
            "legacy"
        }
        val meta = JSONObject().apply {
            put("channelId", channelId)
        }.toString()

        val event = DeviceEvent(
            timestamp = sbn.postTime,
            source = EventSources.Notifications,
            type = EventTypes.NotificationPosted,
            appPackage = sbn.packageName,
            value = 1.0,
            metadataJson = meta,
        )

        sc.launch {
            ep.eventRepository().insertEvents(listOf(event))
        }
    }
}
