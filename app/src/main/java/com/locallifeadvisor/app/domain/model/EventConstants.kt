package com.locallifeadvisor.app.domain.model

object EventSources {
    const val Usage = "usage"
    const val Notifications = "notifications"
    const val Battery = "battery"
}

object EventTypes {
    const val AppOpened = "app_opened"
    const val SessionDuration = "session_duration"
    const val NotificationPosted = "posted"
    const val BatteryLevelChanged = "level_changed"
    const val BatteryChargingState = "charging_state"
    const val BatteryThermalState = "thermal_state"
}
