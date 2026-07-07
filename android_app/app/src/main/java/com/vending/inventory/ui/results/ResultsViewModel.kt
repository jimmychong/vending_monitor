package com.vending.inventory.ui.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vending.inventory.domain.ScanInventoryUseCase
import com.vending.inventory.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ResultsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val scanInventoryUseCase: ScanInventoryUseCase,
) : ViewModel() {

  private val imagePath: String =
      savedStateHandle.get<String>("imagePath")?.let { Routes.decodeImagePath(it) }.orEmpty()

  private val _uiState = MutableStateFlow(ResultsUiState())
  val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

  init {
    if (imagePath.isBlank()) {
      _uiState.update { it.copy(isLoading = false, errorMessage = "Missing image path") }
    } else {
      runScan()
    }
  }

  fun retry() = runScan()

  private fun runScan() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      try {
        val result = scanInventoryUseCase(imagePath)
        _uiState.update {
          it.copy(
              isLoading = false,
              scanResult = result,
              errorMessage =
                  if (result.allTextBlocks.isEmpty()) {
                    "No text detected — try better lighting or move closer"
                  } else {
                    null
                  },
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(isLoading = false, errorMessage = "OCR failed: ${e.message}")
        }
      }
    }
  }
}
