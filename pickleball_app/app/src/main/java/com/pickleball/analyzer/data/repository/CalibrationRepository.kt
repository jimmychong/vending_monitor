package com.pickleball.analyzer.data.repository

import com.pickleball.analyzer.domain.model.CourtCalibration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalibrationRepository @Inject constructor() {
    private val _calibration = MutableStateFlow<CourtCalibration?>(null)
    val calibration: StateFlow<CourtCalibration?> = _calibration.asStateFlow()

    fun setCalibration(calibration: CourtCalibration) {
        _calibration.value = calibration
    }

    fun clear() {
        _calibration.value = null
    }
}
