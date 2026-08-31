package com.pickleball.analyzer.presentation.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickleball.analyzer.data.repository.SessionRepository
import com.pickleball.analyzer.domain.model.AnalysisResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultsUiState(
    val videoUri: String? = null,
    val analysisResult: AnalysisResult? = null,
    val error: String? = null,
)

@HiltViewModel
class ResultsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val session = sessionRepository.getSession(sessionId)
            if (session == null) {
                _uiState.update { it.copy(error = "Session not found") }
            } else {
                _uiState.update {
                    it.copy(
                        videoUri = session.videoUri,
                        analysisResult = session.analysisResult,
                        error = if (session.analysisResult == null) "No analysis available" else null,
                    )
                }
            }
        }
    }
}
