package com.locallifeadvisor.app.domain.usecase

import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.domain.repository.InsightRepository
import com.locallifeadvisor.app.domain.repository.SummaryRepository
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class ClearLocalDataUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val insightRepository: InsightRepository,
    private val summaryRepository: SummaryRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke() {
        eventRepository.deleteAll()
        insightRepository.deleteAll()
        summaryRepository.deleteAll()
        userPreferencesRepository.setLastCollectedEpochMs(0L)
    }
}
