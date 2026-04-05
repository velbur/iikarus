package com.locallifeadvisor.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    fun completeOnboarding(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingCompleted(true)
            onDone()
        }
    }
}
