package com.locallifeadvisor.app.domain.model

data class PermissionState(
    val usageAccessGranted: Boolean,
    val notificationListenerEnabled: Boolean,
    /** Battery metrics do not require a runtime special permission on most devices */
    val batteryAvailable: Boolean = true,
)
