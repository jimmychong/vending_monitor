package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.domain.model.BallDetection
import com.pickleball.analyzer.domain.model.TrackingStatus
import kotlin.math.hypot

/**
 * Kalman-filter ball tracker with velocity estimation, missed-frame prediction,
 * outlier rejection, and stationary false-positive filtering.
 */
class BallTracker(
    private val config: BallTrackingConfig = BallTrackingConfig(),
) {
    private var posX: Float? = null
    private var posY: Float? = null
    private var velX: Float = 0f
    private var velY: Float = 0f
    private var errorCov: Float = 1f
    private var lastTimestampMs: Long = 0L
    private var missedFrames: Int = 0
    private var stationaryFrames: Int = 0
    private var lastPosX: Float? = null
    private var lastPosY: Float? = null

    fun track(detection: BallDetection?): TrackedBallState? {
        val now = detection?.timestampMs ?: lastTimestampMs

        if (detection != null && !isOutlier(detection)) {
            return applyDetection(detection)
        }

        // Missed detection — predict if within limit
        missedFrames++
        if (missedFrames > config.maxMissedFrames || posX == null || posY == null) {
            return markLost(now)
        }

        val dtSec = ((now - lastTimestampMs).coerceAtLeast(1L)) / 1000f
        val predictedX = posX!! + velX * dtSec
        val predictedY = posY!! + velY * dtSec
        errorCov += config.processNoise

        return TrackedBallState(
            normalizedX = predictedX.coerceIn(0f, 1f),
            normalizedY = predictedY.coerceIn(0f, 1f),
            velocityX = velX,
            velocityY = velY,
            confidence = 0f,
            timestampMs = now,
            trackingStatus = TrackingStatus.PREDICTED,
            missedFrames = missedFrames,
            trackingConfidence = (1f / (1f + errorCov)).coerceIn(0f, 0.6f),
        )
    }

    fun currentState(): TrackedBallState? {
        val x = posX ?: return null
        val y = posY ?: return null
        return TrackedBallState(
            normalizedX = x,
            normalizedY = y,
            velocityX = velX,
            velocityY = velY,
            confidence = 0f,
            timestampMs = lastTimestampMs,
            trackingStatus = if (missedFrames == 0) TrackingStatus.DETECTED else TrackingStatus.PREDICTED,
            missedFrames = missedFrames,
            trackingConfidence = (1f / (1f + errorCov)).coerceIn(0f, 1f),
        )
    }

    fun reset() {
        posX = null
        posY = null
        velX = 0f
        velY = 0f
        errorCov = 1f
        lastTimestampMs = 0L
        missedFrames = 0
        stationaryFrames = 0
        lastPosX = null
        lastPosY = null
    }

    private fun applyDetection(detection: BallDetection): TrackedBallState {
        val dtSec = if (lastTimestampMs > 0) {
            ((detection.timestampMs - lastTimestampMs).coerceAtLeast(1L)) / 1000f
        } else {
            0f
        }

        if (detection.confidence < config.minDetectionConfidence) {
            missedFrames++
            return track(null) ?: markLost(detection.timestampMs)!!
        }

        // Check stationary false positive
        if (lastPosX != null && lastPosY != null) {
            val dist = hypot(
                (detection.x - lastPosX!!).toDouble(),
                (detection.y - lastPosY!!).toDouble(),
            ).toFloat()
            if (dist < 0.005f) {
                stationaryFrames++
                if (stationaryFrames > config.maxStationaryFrames) {
                    reset()
                    return markLost(detection.timestampMs)!!
                }
            } else {
                stationaryFrames = 0
            }
        }

        val gain = errorCov / (errorCov + config.measurementNoise)
        val newX = if (posX == null) detection.x else posX!! + gain * (detection.x - posX!!)
        val newY = if (posY == null) detection.y else posY!! + gain * (detection.y - posY!!)

        if (dtSec > 0f && posX != null && posY != null) {
            val rawVx = (newX - posX!!) / dtSec
            val rawVy = (newY - posY!!) / dtSec
            velX = velX + config.smoothingFactor * (rawVx - velX)
            velY = velY + config.smoothingFactor * (rawVy - velY)
        }

        posX = newX
        posY = newY
        errorCov = (1f - gain) * errorCov + config.processNoise
        lastTimestampMs = detection.timestampMs
        lastPosX = detection.x
        lastPosY = detection.y
        missedFrames = 0

        return TrackedBallState(
            normalizedX = newX,
            normalizedY = newY,
            velocityX = velX,
            velocityY = velY,
            confidence = detection.confidence,
            timestampMs = detection.timestampMs,
            trackingStatus = TrackingStatus.DETECTED,
            missedFrames = 0,
            trackingConfidence = (1f / (1f + errorCov)).coerceIn(0f, 1f),
        )
    }

    private fun isOutlier(detection: BallDetection): Boolean {
        if (posX == null || posY == null) return false
        val jump = hypot(
            (detection.x - posX!!).toDouble(),
            (detection.y - posY!!).toDouble(),
        ).toFloat()
        return jump > config.maxPositionJumpNormalized
    }

    private fun markLost(timestampMs: Long): TrackedBallState? {
        if (posX == null || posY == null) return null
        val lost = TrackedBallState(
            normalizedX = posX!!,
            normalizedY = posY!!,
            velocityX = velX,
            velocityY = velY,
            confidence = 0f,
            timestampMs = timestampMs,
            trackingStatus = TrackingStatus.LOST,
            missedFrames = missedFrames,
            trackingConfidence = 0f,
        )
        reset()
        return lost
    }
}
