package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.CourtModel
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import kotlin.math.hypot

/**
 * Estimates ball speed from tracked positions in real-world court coordinates.
 * Results are ESTIMATED — not radar-accurate.
 */
class BallSpeedEstimator(
    private val transformer: CourtCoordinateTransformer,
    private val config: SpeedEstimationConfig = SpeedEstimationConfig(),
    private val courtModel: CourtModel = CourtModel(),
) {
    private val recentSpeeds = ArrayDeque<Float>()

    fun estimateSpeed(previous: TrajectoryPoint, current: TrajectoryPoint): Float? {
        val deltaMs = current.timestampMs - previous.timestampMs
        if (deltaMs <= 0) return null

        val prevWorld = transformer.courtToWorldFeet(previous.courtX, previous.courtY)
        val currWorld = transformer.courtToWorldFeet(current.courtX, current.courtY)

        val distanceFeet = hypot(
            (currWorld.x - prevWorld.x).toDouble(),
            (currWorld.y - prevWorld.y).toDouble(),
        ).toFloat()

        if (distanceFeet < config.minimumTravelDistanceFeet) return smoothedSpeed()

        val speedKmh = (distanceFeet / (deltaMs / 1000f)) * FEET_PER_SECOND_TO_KMH

        if (speedKmh > config.maxSpeedKmh || speedKmh < config.minSpeedKmh) {
            return smoothedSpeed()
        }

        recentSpeeds.addLast(speedKmh)
        while (recentSpeeds.size > config.smoothingWindow) {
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
        private const val FEET_PER_SECOND_TO_KMH = 1.09728f
    }
}
