package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.domain.model.BallDetection
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class BallTrackerTest {

    private lateinit var tracker: BallTracker

    @Before
    fun setup() {
        tracker = BallTracker(BallTrackingConfig(maxMissedFrames = 5))
    }

    @Test
    fun track_firstDetection_returnsDetectedState() {
        val detection = BallDetection(0.5f, 0.5f, 0.9f, 0L)
        val state = tracker.track(detection)
        assertThat(state).isNotNull()
        assertThat(state!!.trackingStatus.name).isEqualTo("DETECTED")
        assertThat(state!!.normalizedX).isWithin(0.01f).of(0.5f)
        assertThat(state.normalizedY).isWithin(0.01f).of(0.5f)
    }

    @Test
    fun track_missingDetection_returnsPredictedState() {
        tracker.track(BallDetection(0.5f, 0.5f, 0.9f, 0L))
        tracker.track(BallDetection(0.52f, 0.48f, 0.85f, 100L))
        val state = tracker.track(null)
        assertThat(state).isNotNull()
        assertThat(state!!.trackingStatus.name).isEqualTo("PREDICTED")
        assertThat(state.missedFrames).isAtLeast(1)
    }

    @Test
    fun track_noisyDetection_smoothsPosition() {
        tracker.track(BallDetection(0.5f, 0.5f, 0.9f, 0L))
        val state = tracker.track(BallDetection(0.8f, 0.8f, 0.7f, 100L))
        assertThat(state).isNotNull()
        // Outlier rejection — should not jump to 0.8
        assertThat(state!!.normalizedX).isLessThan(0.75f)
    }

    @Test
    fun track_exceedsMaxMissedFrames_returnsLost() {
        tracker.track(BallDetection(0.5f, 0.5f, 0.9f, 0L))
        repeat(6) {
            tracker.track(null)
        }
        val state = tracker.currentState()
        assertThat(state).isNull()
    }

    @Test
    fun reset_clearsState() {
        tracker.track(BallDetection(0.5f, 0.5f, 0.9f, 0L))
        tracker.reset()
        assertThat(tracker.currentState()).isNull()
    }
}
