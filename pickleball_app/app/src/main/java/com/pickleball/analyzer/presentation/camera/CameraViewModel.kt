package com.pickleball.analyzer.presentation.camera

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pickleball.analyzer.camera.VideoRecordingManager
import com.pickleball.analyzer.data.repository.CalibrationRepository
import com.pickleball.analyzer.data.repository.SessionRepository
import com.pickleball.analyzer.domain.model.CourtCalibration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CameraUiState(
    val isRecording: Boolean = false,
    val recordingDurationMs: Long = 0L,
    val isCalibrated: Boolean = false,
    val lastRecordedSessionId: Long? = null,
    val error: String? = null,
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val recordingManager: VideoRecordingManager,
    private val sessionRepository: SessionRepository,
    private val calibrationRepository: CalibrationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    val recordingManagerInstance: VideoRecordingManager = recordingManager

    init {
        viewModelScope.launch {
            calibrationRepository.calibration.collect { cal ->
                _uiState.update { it.copy(isCalibrated = cal != null) }
            }
        }
    }

    fun onRecordingStarted() {
        _uiState.update { it.copy(isRecording = true, recordingDurationMs = 0L, error = null) }
    }

    fun updateDuration(ms: Long) {
        _uiState.update { it.copy(recordingDurationMs = ms) }
    }

    fun stopRecording(onSessionCreated: (Long) -> Unit) {
        recordingManager.stopRecording { uri, durationMs ->
            viewModelScope.launch {
                val calibration = calibrationRepository.calibration.value
                val sessionId = sessionRepository.createSession(uri, durationMs, calibration)
                _uiState.update {
                    it.copy(
                        isRecording = false,
                        lastRecordedSessionId = sessionId,
                    )
                }
                onSessionCreated(sessionId)
            }
        }
    }

    fun setError(message: String) {
        _uiState.update { it.copy(error = message, isRecording = false) }
    }
}
