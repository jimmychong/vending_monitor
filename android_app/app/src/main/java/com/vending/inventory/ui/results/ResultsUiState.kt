package com.vending.inventory.ui.results

import com.vending.inventory.domain.model.ScanResult

data class ResultsUiState(
    val isLoading: Boolean = true,
    val scanResult: ScanResult? = null,
    val errorMessage: String? = null,
)
