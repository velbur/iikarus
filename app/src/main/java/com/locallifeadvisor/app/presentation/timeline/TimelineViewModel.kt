package com.locallifeadvisor.app.presentation.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.model.DeviceEvent
import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.presentation.util.localDayRangeMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val eventRepository: EventRepository,
) : ViewModel() {

    private val dayRange = MutableStateFlow(localDayRangeMillis())
    private val sourceFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TimelineUiState> = combine(dayRange, sourceFilter) { range, src ->
        range to src
    }.flatMapLatest { (range, src) ->
        val (start, end) = range
        eventRepository.observeEventsBetween(start, end).map { list ->
            val filtered = if (src == null) list else list.filter { it.source == src }
            TimelineUiState(
                events = filtered,
                sourceFilter = src,
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        TimelineUiState(emptyList(), null),
    )

    fun setSourceFilter(source: String?) {
        sourceFilter.value = source
    }

    fun refreshDay() {
        dayRange.value = localDayRangeMillis()
    }
}

data class TimelineUiState(
    val events: List<DeviceEvent>,
    val sourceFilter: String?,
)
