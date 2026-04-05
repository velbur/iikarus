package com.locallifeadvisor.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val usageCollectionEnabled: Flow<Boolean>
    val notificationCollectionEnabled: Flow<Boolean>
    val batteryCollectionEnabled: Flow<Boolean>
    val calendarCollectionEnabled: Flow<Boolean>
    val debugMode: Flow<Boolean>
    val onboardingCompleted: Flow<Boolean>
    val lastCollectedEpochMs: Flow<Long>

    suspend fun setUsageCollectionEnabled(enabled: Boolean)
    suspend fun setNotificationCollectionEnabled(enabled: Boolean)
    suspend fun setBatteryCollectionEnabled(enabled: Boolean)
    suspend fun setCalendarCollectionEnabled(enabled: Boolean)
    suspend fun setDebugMode(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setLastCollectedEpochMs(epochMs: Long)

    suspend fun usageCollectionEnabled(): Boolean
    suspend fun notificationCollectionEnabled(): Boolean
    suspend fun batteryCollectionEnabled(): Boolean
}
