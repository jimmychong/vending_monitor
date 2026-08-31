package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.domain.model.BallDetection
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class BallTrackerTest {

    private lateinit var tracker: BallTracker

    @Before
    fun setup() {
        tracker = BallTracker()
    }

    @Test
    fun track_firstDetection_returnsPosition() {
        val detection = BallDetection(100f, 200f, 0.9f, 0L)
        val tracked = tracker.track(detection)
        assertThat(tracked).isNotNull()
        assertThat(tracked!!.imageX).isWithin(1f).of(100f)
        assertThat(tracked.imageY).isWithin(1f).of(200f)
    }

    @Test
    fun track_missingDetection_returnsPredictedPosition() {
        tracker.track(BallDetection(100f, 200f, 0.9f, 0L))
        tracker.track(BallDetection(110f, 190f, 0.85f, 100L))
        val tracked = tracker.track(null)
        assertThat(tracked).isNotNull()
        assertThat(tracked!!.trackingConfidence).isLessThan(1f)
    }

    @Test
    fun track_noisyDetection_smoothsPosition() {
        tracker.track(BallDetection(100f, 200f, 0.9f, 0L))
        val tracked = tracker.track(BallDetection(150f, 250f, 0.7f, 100L))
        assertThat(tracked).isNotNull()
        assertThat(tracked!!.imageX).isLessThan(150f)
        assertThat(tracked.imageX).isGreaterThan(100f)
    }

    @Test
    fun reset_clearsState() {
        tracker.track(BallDetection(100f, 200f, 0.9f, 0L))
        tracker.reset()
        val tracked = tracker.track(null)
        assertThat(tracked).isNull()
    }
}
