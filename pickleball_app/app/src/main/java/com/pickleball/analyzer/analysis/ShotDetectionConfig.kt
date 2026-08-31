package com.pickleball.analyzer.analysis

data class ShotDetectionConfig(
    val directionChangeThreshold: Float = 0.45f,
    val minShotIntervalMs: Long = 800L,
    val minVelocityNormalized: Float = 0.02f,
    val playerHitZoneCourtY: Float = 0.65f,
)
