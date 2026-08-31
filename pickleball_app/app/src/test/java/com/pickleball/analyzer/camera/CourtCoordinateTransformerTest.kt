package com.pickleball.analyzer.camera

import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtPoint
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class CourtCoordinateTransformerTest {

    private lateinit var transformer: CourtCoordinateTransformer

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
        transformer = CourtCoordinateTransformer(calibration)
    }

    @Test
    fun imageToCourt_nearLeftCorner_mapsToOrigin() {
        val court = transformer.imageToCourt(100f, 900f)
        assertThat(court.x).isWithin(0.05f).of(0f)
        assertThat(court.y).isWithin(0.05f).of(0f)
    }

    @Test
    fun imageToCourt_farRightCorner_mapsToOneOne() {
        val court = transformer.imageToCourt(800f, 100f)
        assertThat(court.x).isWithin(0.05f).of(1f)
        assertThat(court.y).isWithin(0.05f).of(1f)
    }

    @Test
    fun courtToImage_roundTrip_preservesCoordinates() {
        val original = CourtPoint(540f, 500f)
        val court = transformer.imageToCourt(original.x, original.y)
        val back = transformer.courtToImage(court.x, court.y)
        assertThat(back.x).isWithin(5f).of(original.x)
        assertThat(back.y).isWithin(5f).of(original.y)
    }

    @Test
    fun courtToWorldFeet_fullCourtWidth_is20Feet() {
        val world = transformer.courtToWorldFeet(1f, 0.5f)
        assertThat(world.x).isWithin(0.1f).of(20f)
    }
}
