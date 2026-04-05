package com.locallifeadvisor.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.model.DailySummary
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.model.PermissionState
import com.locallifeadvisor.app.domain.repository.InsightRepository
import com.locallifeadvisor.app.domain.repository.PermissionRepository
import com.locallifeadvisor.app.domain.repository.SummaryRepository
import com.locallifeadvisor.app.presentation.util.localDayRangeMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    summaryRepository: SummaryRepository,
    insightRepository: InsightRepository,
    private val permissionRepository: PermissionRepository,
) : ViewModel() {

    private val dayRange = MutableStateFlow(localDayRangeMillis())

    private val permissionMutable = MutableStateFlow(permissionRepository.refreshPermissionState())
    val permissionState: StateFlow<PermissionState> = permissionMutable.asStateFlow()

    val summary: StateFlow<DailySummary?> = summaryRepository.observeLatestSummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val insights: StateFlow<List<Insight>> = dayRange
        .flatMapLatest { (start, end) ->
            insightRepository.observeInsightsBetween(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<HomeUiState> = combine(summary, insights, permissionMutable) { s, i, p ->
        HomeUiState(
            summary = s,
            insights = i,
            permissionState = p,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        HomeUiState(null, emptyList(), permissionMutable.value),
    )

    fun refreshDay() {
        dayRange.value = localDayRangeMillis()
    }

    fun refreshPermissions() {
        permissionMutable.value = permissionRepository.refreshPermissionState()
    }
}

data class HomeUiState(
    val summary: DailySummary?,
    val insights: List<Insight>,
    val permissionState: PermissionState,
)
