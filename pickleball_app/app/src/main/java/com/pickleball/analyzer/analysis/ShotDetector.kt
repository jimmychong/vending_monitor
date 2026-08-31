package com.pickleball.analyzer.analysis

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.CourtPosition
import com.pickleball.analyzer.domain.model.PlayerDetection
import com.pickleball.analyzer.domain.model.ShotEvent
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.pickleball.analyzer.tracking.BallSpeedEstimator
import com.pickleball.analyzer.domain.model.TrackingStatus
import com.pickleball.analyzer.vision.ShotClassifier

/**
 * Detects shots from ball trajectory direction changes near player hit zone.
 */
class ShotDetector(
    private val transformer: CourtCoordinateTransformer,
    private val speedEstimator: BallSpeedEstimator,
    private val shotClassifier: ShotClassifier,
    private val config: ShotDetectionConfig = ShotDetectionConfig(),
) {
    private var lastShotTimestampMs: Long = 0L

    fun detectShots(
        trajectory: List<TrajectoryPoint>,
        playerDetections: List<PlayerDetection>,
    ): List<ShotEvent> {
        if (trajectory.size < 4) return emptyList()

        val shots = mutableListOf<ShotEvent>()
        lastShotTimestampMs = 0L

        for (i in 3 until trajectory.size) {
            val prev2 = trajectory[i - 3]
            val prev = trajectory[i - 2]
            val mid = trajectory[i - 1]
            val curr = trajectory[i]

            // Skip predicted/lost points for shot trigger
            if (curr.trackingStatus == TrackingStatus.LOST) continue

            val v1x = mid.courtX - prev.courtX
            val v1y = mid.courtY - prev.courtY
            val v2x = curr.courtX - mid.courtX
            val v2y = curr.courtY - mid.courtY

            val mag1 = kotlin.math.hypot(v1x.toDouble(), v1y.toDouble()).toFloat()
            val mag2 = kotlin.math.hypot(v2x.toDouble(), v2y.toDouble()).toFloat()
            if (mag1 < config.minVelocityNormalized || mag2 < config.minVelocityNormalized) continue

            val dot = v1x * v2x + v1y * v2y
            val cosAngle = (dot / (mag1 * mag2)).coerceIn(-1f, 1f)
            val directionChange = 1f - cosAngle

            if (directionChange < config.directionChangeThreshold) continue
            if (curr.timestampMs - lastShotTimestampMs < config.minShotIntervalMs) continue

            // Ball moving toward player then away
            val approaching = prev2.courtY > mid.courtY && mid.courtY >= curr.courtY - 0.05f
            val inHitZone = mid.courtY >= config.playerHitZoneCourtY || curr.courtY >= config.playerHitZoneCourtY
            if (!approaching && !inHitZone) continue

            val player = findNearestPlayer(playerDetections, curr.timestampMs)
            val speed = speedEstimator.estimateSpeed(prev, curr) ?: continue

            val courtPos = CourtPosition(curr.courtX, curr.courtY)
            val shotType = shotClassifier.classify(
                player = player,
                ballCourtPosition = courtPos,
                trajectory = trajectory.subList(0, i + 1),
                timestampMs = curr.timestampMs,
            )

            shots.add(
                ShotEvent(
                    timestampMs = curr.timestampMs,
                    playerId = player?.playerId ?: 0,
                    shotType = shotType,
                    ballPosition = courtPos,
                    imageX = curr.imageX,
                    imageY = curr.imageY,
                    estimatedSpeedKmh = speed,
                ),
            )
            lastShotTimestampMs = curr.timestampMs
        }

        return shots
    }

    private fun findNearestPlayer(
        detections: List<PlayerDetection>,
        timestampMs: Long,
    ): PlayerDetection? {
        return detections.minByOrNull { kotlin.math.abs(it.timestampMs - timestampMs) }
    }
}
