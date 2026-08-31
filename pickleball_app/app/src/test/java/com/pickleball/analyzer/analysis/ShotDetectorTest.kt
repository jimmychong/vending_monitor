package com.pickleball.analyzer.analysis

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtPoint
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.pickleball.analyzer.tracking.BallSpeedEstimator
import com.pickleball.analyzer.tracking.SpeedEstimationConfig
import com.pickleball.analyzer.vision.HeuristicShotClassifier
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class ShotDetectorTest {

    private lateinit var shotDetector: ShotDetector

    @Before
    fun setup() {
        val calibration = CourtCalibration(
            nearLeft = CourtPoint(0f, 100f),
            nearRight = CourtPoint(100f, 100f),
            farLeft = CourtPoint(0f, 0f),
            farRight = CourtPoint(100f, 0f),
            imageWidth = 100,
            imageHeight = 100,
        )
        val transformer = CourtCoordinateTransformer(calibration)
        val speedEstimator = BallSpeedEstimator(transformer, SpeedEstimationConfig())
        val classifier = HeuristicShotClassifier()
        shotDetector = ShotDetector(
            transformer = transformer,
            speedEstimator = speedEstimator,
            shotClassifier = classifier,
            config = ShotDetectionConfig(
                directionChangeThreshold = 0.3f,
                minShotIntervalMs = 100L,
                minVelocityNormalized = 0.01f,
                playerHitZoneCourtY = 0.5f,
            ),
        )
    }

    @Test
    fun detectShots_directionChangeInHitZone_detectsShot() {
        val trajectory = listOf(
            TrajectoryPoint(10f, 90f, 0.1f, 0.9f, 0L),
            TrajectoryPoint(30f, 75f, 0.3f, 0.75f, 100L),
            TrajectoryPoint(50f, 60f, 0.5f, 0.6f, 200L),
            TrajectoryPoint(30f, 45f, 0.3f, 0.45f, 300L),
            TrajectoryPoint(10f, 30f, 0.1f, 0.3f, 400L),
        )
        val shots = shotDetector.detectShots(trajectory, emptyList())
        assertThat(shots).isNotEmpty()
    }

    @Test
    fun detectShots_straightLine_noShots() {
        val trajectory = listOf(
            TrajectoryPoint(10f, 90f, 0.1f, 0.9f, 0L),
            TrajectoryPoint(20f, 80f, 0.2f, 0.8f, 100L),
            TrajectoryPoint(30f, 70f, 0.3f, 0.7f, 200L),
            TrajectoryPoint(40f, 60f, 0.4f, 0.6f, 300L),
        )
        val shots = shotDetector.detectShots(trajectory, emptyList())
        assertThat(shots).isEmpty()
    }

    @Test
    fun detectShots_tooFewPoints_returnsEmpty() {
        val trajectory = listOf(
            TrajectoryPoint(10f, 90f, 0.1f, 0.9f, 0L),
            TrajectoryPoint(20f, 80f, 0.2f, 0.8f, 100L),
        )
        val shots = shotDetector.detectShots(trajectory, emptyList())
        assertThat(shots).isEmpty()
    }
}
