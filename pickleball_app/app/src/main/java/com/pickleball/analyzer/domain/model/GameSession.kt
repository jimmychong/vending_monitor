package com.pickleball.analyzer.domain.model

data class GameSession(
    val id: Long = 0,
    val videoUri: String,
    val recordedAtMs: Long,
    val durationMs: Long,
    val calibration: CourtCalibration?,
    val analysisResult: AnalysisResult?,
)
