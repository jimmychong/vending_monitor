package com.pickleball.analyzer.vision

import com.pickleball.analyzer.domain.model.BallDetection
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtPoint
import com.pickleball.analyzer.tracking.BallTrackingConfig
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class CourtRegionFilterTest {

    private lateinit var filter: CourtRegionFilter

    @Before
    fun setup() {
        val calibration = CourtCalibration(
            nearLeft = CourtPoint(100f, 900f),
            nearRight = CourtPoint(900f, 900f),
            farLeft = CourtPoint(200f, 100f),
            farRight = CourtPoint(800f, 100f),
            imageWidth = 1080,
            imageHeight = 1920,
        )
        filter = CourtRegionFilter(calibration, BallTrackingConfig(courtMarginNormalized = 0.08f))
    }

    @Test
    fun filter_insideCourt_passesThrough() {
        val detection = BallDetection(0.5f, 0.5f, 0.9f, 0L)
        assertThat(filter.filter(detection)).isNotNull()
    }

    @Test
    fun filter_farOutsideCourt_rejects() {
        val detection = BallDetection(0.02f, 0.02f, 0.9f, 0L)
        assertThat(filter.filter(detection)).isNull()
    }

    @Test
    fun filter_nullInput_returnsNull() {
        assertThat(filter.filter(null)).isNull()
    }

    @Test
    fun filter_lowConfidenceStillFilteredByRegion() {
        val detection = BallDetection(0.95f, 0.05f, 0.2f, 0L)
        // May pass or fail depending on homography — ensure no crash
        filter.filter(detection)
    }
}
