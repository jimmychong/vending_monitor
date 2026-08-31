package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.domain.model.BallDetection
import com.pickleball.analyzer.domain.model.TrajectoryPoint

data class TrackedBall(
    val imageX: Float,
    val imageY: Float,
    val confidence: Float,
    val timestampMs: Long,
    val trackingConfidence: Float,
)

/**
 * Lightweight Kalman-style smoother for ball positions.
 */
class BallTracker(
    private val processNoise: Float = 0.01f,
    private val measurementNoise: Float = 0.1f,
) {
    private var estimateX: Float? = null
    private var estimateY: Float? = null
    private var errorCovariance: Float = 1f
    private var lastTimestampMs: Long = 0L

    fun track(detection: BallDetection?): TrackedBall? {
        if (detection == null) {
            errorCovariance += processNoise
            val x = estimateX ?: return null
            val y = estimateY ?: return null
            return TrackedBall(
                imageX = x,
                imageY = y,
                confidence = 0f,
                timestampMs = lastTimestampMs,
                trackingConfidence = (1f / (1f + errorCovariance)).coerceIn(0f, 1f),
            )
        }

        val kalmanGain = errorCovariance / (errorCovariance + measurementNoise)
        estimateX = if (estimateX == null) {
            detection.x
        } else {
            estimateX!! + kalmanGain * (detection.x - estimateX!!)
        }
        estimateY = if (estimateY == null) {
            detection.y
        } else {
            estimateY!! + kalmanGain * (detection.y - estimateY!!)
        }
        errorCovariance = (1f - kalmanGain) * errorCovariance + processNoise
        lastTimestampMs = detection.timestampMs

        return TrackedBall(
            imageX = estimateX!!,
            imageY = estimateY!!,
            confidence = detection.confidence,
            timestampMs = detection.timestampMs,
            trackingConfidence = (1f / (1f + errorCovariance)).coerceIn(0f, 1f),
        )
    }

    fun reset() {
        estimateX = null
        estimateY = null
        errorCovariance = 1f
        lastTimestampMs = 0L
    }

    fun directionChange(previous: TrajectoryPoint, current: TrajectoryPoint): Float {
        val prevIdx = maxOf(0, previous.timestampMs - 200)
        val dx = current.courtX - previous.courtX
        val dy = current.courtY - previous.courtY
        val mag = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        return mag
    }
}
