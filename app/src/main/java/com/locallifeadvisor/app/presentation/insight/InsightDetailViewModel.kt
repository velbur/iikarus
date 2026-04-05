package com.locallifeadvisor.app.presentation.insight

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallifeadvisor.app.domain.llm.LocalLlmEngine
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.repository.InsightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InsightDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val insightRepository: InsightRepository,
    private val localLlmEngine: LocalLlmEngine,
) : ViewModel() {

    private val insightId: Long =
        savedStateHandle.get<Long>("id")
            ?: savedStateHandle.get<String>("id")?.toLongOrNull()
            ?: -1L

    private val _insight = MutableStateFlow<Insight?>(null)
    val insight: StateFlow<Insight?> = _insight.asStateFlow()

    private val _llmText = MutableStateFlow<String?>(null)
    val llmText: StateFlow<String?> = _llmText.asStateFlow()

    private val _llmLoading = MutableStateFlow(false)
    val llmLoading: StateFlow<Boolean> = _llmLoading.asStateFlow()

    init {
        if (insightId > 0) {
            viewModelScope.launch {
                _insight.value = insightRepository.getInsightById(insightId)
            }
        }
    }

    fun explainWithLocalLlm() {
        val ins = _insight.value ?: return
        viewModelScope.launch {
            _llmLoading.value = true
            try {
                _llmText.value = localLlmEngine.explainInsight(ins)
            } finally {
                _llmLoading.value = false
            }
        }
    }
}
