package com.pickleball.analyzer.vision

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.BallDetection
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.tracking.BallTrackingConfig

/**
 * Filters ball detections to the calibrated court region (+ margin).
 * Reduces false positives from lights, walls, ceiling, etc.
 */
class CourtRegionFilter(
    private val calibration: CourtCalibration,
    private val config: BallTrackingConfig = BallTrackingConfig(),
) {
    private val transformer = CourtCoordinateTransformer(calibration)
    private val margin = config.courtMarginNormalized

    fun filter(detection: BallDetection?): BallDetection? {
        if (detection == null) return null
        val court = transformer.imageToCourt(
            detection.x * calibration.imageWidth,
            detection.y * calibration.imageHeight,
        )
        if (court.x < -margin || court.x > 1f + margin) return null
        if (court.y < -margin || court.y > 1f + margin) return null
        return detection
    }
}
