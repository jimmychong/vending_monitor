package com.pickleball.analyzer.tracking

/**
 * Configurable thresholds for ball tracking pipeline.
 * All magic numbers live here — do not scatter through the codebase.
 */
data class BallTrackingConfig(
    val minDetectionConfidence: Float = 0.35f,
    val maxSpeedKmh: Float = 120f,
    val maxAccelerationMps2: Float = 80f,
    val maxMissedFrames: Int = 5,
    val smoothingFactor: Float = 0.3f,
    val maxPositionJumpNormalized: Float = 0.15f,
    val maxStationaryFrames: Int = 15,
    val processNoise: Float = 0.008f,
    val measurementNoise: Float = 0.05f,
    val inferenceFrameIntervalMs: Long = 66L, // ~15 FPS inference
    val courtMarginNormalized: Float = 0.08f,
)
