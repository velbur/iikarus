package com.locallifeadvisor.app.data.repository

import com.locallifeadvisor.app.data.local.preferences.UserPreferencesDataStore
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val store: UserPreferencesDataStore,
) : UserPreferencesRepository {
    override val usageCollectionEnabled: Flow<Boolean> = store.usageCollectionEnabled
    override val notificationCollectionEnabled: Flow<Boolean> = store.notificationCollectionEnabled
    override val batteryCollectionEnabled: Flow<Boolean> = store.batteryCollectionEnabled
    override val calendarCollectionEnabled: Flow<Boolean> = store.calendarCollectionEnabled
    override val debugMode: Flow<Boolean> = store.debugMode
    override val onboardingCompleted: Flow<Boolean> = store.onboardingCompleted
    override val lastCollectedEpochMs: Flow<Long> = store.lastCollectedEpochMs

    override suspend fun setUsageCollectionEnabled(enabled: Boolean) = store.setUsageCollectionEnabled(enabled)
    override suspend fun setNotificationCollectionEnabled(enabled: Boolean) =
        store.setNotificationCollectionEnabled(enabled)

    override suspend fun setBatteryCollectionEnabled(enabled: Boolean) = store.setBatteryCollectionEnabled(enabled)
    override suspend fun setCalendarCollectionEnabled(enabled: Boolean) = store.setCalendarCollectionEnabled(enabled)
    override suspend fun setDebugMode(enabled: Boolean) = store.setDebugMode(enabled)
    override suspend fun setOnboardingCompleted(completed: Boolean) = store.setOnboardingCompleted(completed)
    override suspend fun setLastCollectedEpochMs(epochMs: Long) = store.setLastCollectedEpochMs(epochMs)

    override suspend fun usageCollectionEnabled(): Boolean = store.usageCollectionEnabledSnapshot()
    override suspend fun notificationCollectionEnabled(): Boolean = store.notificationCollectionEnabledSnapshot()
    override suspend fun batteryCollectionEnabled(): Boolean = store.batteryCollectionEnabledSnapshot()
}
