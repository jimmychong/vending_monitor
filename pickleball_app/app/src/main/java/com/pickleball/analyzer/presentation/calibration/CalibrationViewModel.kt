package com.pickleball.analyzer.presentation.calibration

import androidx.lifecycle.ViewModel
import com.pickleball.analyzer.data.repository.CalibrationRepository
import com.pickleball.analyzer.domain.model.CourtCalibration
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CalibrationViewModel @Inject constructor(
    private val calibrationRepository: CalibrationRepository,
) : ViewModel() {
    fun saveCalibration(calibration: CourtCalibration) {
        calibrationRepository.setCalibration(calibration)
    }
}
