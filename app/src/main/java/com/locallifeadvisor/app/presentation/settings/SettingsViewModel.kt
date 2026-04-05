package com.locallifeadvisor.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import com.locallifeadvisor.app.domain.usecase.ClearLocalDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val clearLocalDataUseCase: ClearLocalDataUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        userPreferencesRepository.usageCollectionEnabled,
        userPreferencesRepository.notificationCollectionEnabled,
        userPreferencesRepository.batteryCollectionEnabled,
        userPreferencesRepository.calendarCollectionEnabled,
        userPreferencesRepository.debugMode,
    ) { usage, notif, battery, calendar, debug ->
        SettingsUiState(
            usageEnabled = usage,
            notificationsEnabled = notif,
            batteryEnabled = battery,
            calendarEnabled = calendar,
            debugMode = debug,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingsUiState(true, true, true, false, false),
    )

    fun setUsage(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setUsageCollectionEnabled(enabled) }
    }

    fun setNotifications(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setNotificationCollectionEnabled(enabled) }
    }

    fun setBattery(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setBatteryCollectionEnabled(enabled) }
    }

    fun setCalendar(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setCalendarCollectionEnabled(enabled) }
    }

    fun setDebug(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setDebugMode(enabled) }
    }

    fun clearLocalDatabase(onDone: () -> Unit) {
        viewModelScope.launch {
            clearLocalDataUseCase()
            onDone()
        }
    }
}

data class SettingsUiState(
    val usageEnabled: Boolean,
    val notificationsEnabled: Boolean,
    val batteryEnabled: Boolean,
    val calendarEnabled: Boolean,
    val debugMode: Boolean,
)
