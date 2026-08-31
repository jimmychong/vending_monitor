package com.pickleball.analyzer.tracking

data class SpeedEstimationConfig(
    val minSpeedKmh: Float = 5f,
    val maxSpeedKmh: Float = 120f,
    val smoothingWindow: Int = 3,
    val minimumTravelDistanceFeet: Float = 0.5f,
)
