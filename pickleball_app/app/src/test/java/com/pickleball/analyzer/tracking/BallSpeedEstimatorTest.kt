package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtPoint
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class BallSpeedEstimatorTest {

    private lateinit var estimator: BallSpeedEstimator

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
        estimator = BallSpeedEstimator(
            transformer,
            SpeedEstimationConfig(minSpeedKmh = 5f, maxSpeedKmh = 120f),
        )
    }

    @Test
    fun estimateSpeed_normalMovement_returnsPositiveSpeed() {
        val prev = TrajectoryPoint(50f, 80f, 0.5f, 0.8f, 0L)
        val curr = TrajectoryPoint(50f, 60f, 0.5f, 0.6f, 100L)
        val speed = estimator.estimateSpeed(prev, curr)
        assertThat(speed).isNotNull()
        assertThat(speed!!).isGreaterThan(0f)
    }

    @Test
    fun estimateSpeed_unrealisticSpeed_returnsNull() {
        val prev = TrajectoryPoint(0f, 0f, 0f, 0f, 0L)
        val curr = TrajectoryPoint(100f, 100f, 1f, 1f, 1L)
        val speed = estimator.estimateSpeed(prev, curr)
        assertThat(speed).isNull()
    }

    @Test
    fun estimateSpeed_zeroDeltaTime_returnsNull() {
        val point = TrajectoryPoint(50f, 50f, 0.5f, 0.5f, 100L)
        val speed = estimator.estimateSpeed(point, point)
        assertThat(speed).isNull()
    }
}
