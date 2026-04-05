package com.locallifeadvisor.app.domain.analytics

object InsightRuleThresholds {
    const val LATE_NIGHT_HOUR = 23
    const val LATE_NIGHT_SOCIAL_OPENS_PER_WEEK = 5
    const val MORNING_START_HOUR = 6
    const val MORNING_END_HOUR = 10
    const val MESSENGER_SWITCHES_MORNING = 12
    const val NOTIFICATION_HIGH = 25
    const val NOTIFICATION_LOW_USAGE_MS = 5 * 60 * 1000L
    const val TOP_APPS_SHARE_PERCENT = 0.55
    const val NIGHT_START_HOUR = 0
    const val NIGHT_END_HOUR = 6
    const val NIGHT_USAGE_MS = 45 * 60 * 1000L
    const val BATTERY_DROP_PER_HOUR = 18
    const val THERMAL_TEMP_TENTHS = 400 // 40.0°C * 10 (BatteryManager extra)
}
