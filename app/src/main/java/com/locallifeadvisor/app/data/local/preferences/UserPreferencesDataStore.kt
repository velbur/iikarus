package com.locallifeadvisor.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "local_life_advisor_prefs")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore get() = context.userDataStore

    private object Keys {
        val usage = booleanPreferencesKey("collect_usage")
        val notifications = booleanPreferencesKey("collect_notifications")
        val battery = booleanPreferencesKey("collect_battery")
        val calendar = booleanPreferencesKey("collect_calendar")
        val debug = booleanPreferencesKey("debug_mode")
        val onboarding = booleanPreferencesKey("onboarding_done")
        val lastCollected = longPreferencesKey("last_collected_epoch_ms")
    }

    val usageCollectionEnabled: Flow<Boolean> = dataStore.data.map { it[Keys.usage] ?: true }
    val notificationCollectionEnabled: Flow<Boolean> = dataStore.data.map { it[Keys.notifications] ?: true }
    val batteryCollectionEnabled: Flow<Boolean> = dataStore.data.map { it[Keys.battery] ?: true }
    val calendarCollectionEnabled: Flow<Boolean> = dataStore.data.map { it[Keys.calendar] ?: false }
    val debugMode: Flow<Boolean> = dataStore.data.map { it[Keys.debug] ?: false }
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[Keys.onboarding] ?: false }
    val lastCollectedEpochMs: Flow<Long> = dataStore.data.map { it[Keys.lastCollected] ?: 0L }

    suspend fun setUsageCollectionEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.usage] = enabled }
    }

    suspend fun setNotificationCollectionEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.notifications] = enabled }
    }

    suspend fun setBatteryCollectionEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.battery] = enabled }
    }

    suspend fun setCalendarCollectionEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.calendar] = enabled }
    }

    suspend fun setDebugMode(enabled: Boolean) {
        dataStore.edit { it[Keys.debug] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.onboarding] = completed }
    }

    suspend fun setLastCollectedEpochMs(epochMs: Long) {
        dataStore.edit { it[Keys.lastCollected] = epochMs }
    }

    suspend fun usageCollectionEnabledSnapshot(): Boolean =
        dataStore.data.map { it[Keys.usage] ?: true }.first()

    suspend fun notificationCollectionEnabledSnapshot(): Boolean =
        dataStore.data.map { it[Keys.notifications] ?: true }.first()

    suspend fun batteryCollectionEnabledSnapshot(): Boolean =
        dataStore.data.map { it[Keys.battery] ?: true }.first()
}
