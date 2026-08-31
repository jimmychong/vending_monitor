package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.CourtModel
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import kotlin.math.hypot

/**
 * Estimates ball speed from consecutive tracked positions in real-world court coordinates.
 * Speeds are labeled as ESTIMATED — not radar-accurate.
 */
class BallSpeedEstimator(
    private val transformer: CourtCoordinateTransformer,
    private val courtModel: CourtModel = CourtModel(),
    private val maxSpeedKmh: Float = MAX_REALISTIC_SPEED_KMH,
    private val smoothingWindow: Int = 3,
) {
    private val recentSpeeds = ArrayDeque<Float>()

    fun estimateSpeed(
        previous: TrajectoryPoint,
        current: TrajectoryPoint,
    ): Float? {
        val deltaMs = current.timestampMs - previous.timestampMs
        if (deltaMs <= 0) return null

        val prevWorld = transformer.courtToWorldFeet(previous.courtX, previous.courtY)
        val currWorld = transformer.courtToWorldFeet(current.courtX, current.courtY)

        val distanceFeet = hypot(
            (currWorld.x - prevWorld.x).toDouble(),
            (currWorld.y - prevWorld.y).toDouble(),
        ).toFloat()

        val speedFps = distanceFeet / (deltaMs / 1000f)
        val speedKmh = speedFps * FEET_PER_SECOND_TO_KMH

        if (speedKmh > maxSpeedKmh || speedKmh < MIN_REALISTIC_SPEED_KMH) {
            return smoothedSpeed()
        }

        recentSpeeds.addLast(speedKmh)
        while (recentSpeeds.size > smoothingWindow) {
            recentSpeeds.removeFirst()
        }
        return smoothedSpeed()
    }

    fun reset() {
        recentSpeeds.clear()
    }

    private fun smoothedSpeed(): Float? {
        if (recentSpeeds.isEmpty()) return null
        return recentSpeeds.average().toFloat()
    }

    companion object {
        const val MAX_REALISTIC_SPEED_KMH = 120f
        const val MIN_REALISTIC_SPEED_KMH = 5f
        private const val FEET_PER_SECOND_TO_KMH = 1.09728f
    }
}
