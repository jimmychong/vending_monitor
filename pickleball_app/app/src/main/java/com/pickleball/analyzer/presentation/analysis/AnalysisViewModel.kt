package com.pickleball.analyzer.presentation.analysis

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickleball.analyzer.analysis.AnalysisStage
import com.pickleball.analyzer.analysis.VideoAnalyzer
import com.pickleball.analyzer.data.repository.SessionRepository
import com.pickleball.analyzer.domain.model.AnalysisResult
import com.pickleball.analyzer.domain.model.CourtCalibration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.net.Uri
import javax.inject.Inject

data class AnalysisUiState(
    val stage: AnalysisStage = AnalysisStage.EXTRACTING_FRAMES,
    val progress: Float = 0f,
    val isComplete: Boolean = false,
    val error: String? = null,
    val result: AnalysisResult? = null,
)

@HiltViewModel
class AnalysisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val videoAnalyzer: VideoAnalyzer,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    init {
        startAnalysis()
    }

    private fun startAnalysis() {
        viewModelScope.launch {
            try {
                val session = sessionRepository.getSession(sessionId)
                    ?: throw IllegalStateException("Session not found")
                val calibration = session.calibration
                    ?: defaultCalibration()

                val result = videoAnalyzer.analyze(
                    videoUri = Uri.parse(session.videoUri),
                    calibration = calibration,
                ) { stage, progress ->
                    _uiState.update { it.copy(stage = stage, progress = progress) }
                }

                val updatedSession = session.copy(analysisResult = result)
                sessionRepository.updateSession(updatedSession)

                _uiState.update {
                    it.copy(isComplete = true, result = result, progress = 1f)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Analysis failed") }
            }
        }
    }

    private fun defaultCalibration(): CourtCalibration = CourtCalibration(
        nearLeft = com.pickleball.analyzer.domain.model.CourtPoint(100f, 800f),
        nearRight = com.pickleball.analyzer.domain.model.CourtPoint(980f, 800f),
        farLeft = com.pickleball.analyzer.domain.model.CourtPoint(200f, 200f),
        farRight = com.pickleball.analyzer.domain.model.CourtPoint(880f, 200f),
        imageWidth = 1080,
        imageHeight = 1920,
    )
}
