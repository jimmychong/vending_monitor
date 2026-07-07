package com.vending.inventory.ui.camera

import androidx.lifecycle.ViewModel
import com.vending.inventory.data.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val photoRepository: PhotoRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(CameraUiState())
  val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

  /** Returns the destination file for CameraX ImageCapture. */
  fun createOutputFile(): File = photoRepository.createPhotoFile()

  fun onCaptureStarted() {
    _uiState.update { it.copy(isCapturing = true, errorMessage = null) }
  }

  fun onCaptureSuccess() {
    _uiState.update { it.copy(isCapturing = false) }
  }

  fun onCaptureError(message: String) {
    _uiState.update { it.copy(isCapturing = false, errorMessage = message) }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }
}
