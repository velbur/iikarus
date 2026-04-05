package com.locallifeadvisor.app.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<StartupUiState?>(null)
    val state: StateFlow<StartupUiState?> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val done = userPreferencesRepository.onboardingCompleted.first()
            _state.value = StartupUiState(onboardingCompleted = done)
        }
    }
}

data class StartupUiState(
    val onboardingCompleted: Boolean,
)
