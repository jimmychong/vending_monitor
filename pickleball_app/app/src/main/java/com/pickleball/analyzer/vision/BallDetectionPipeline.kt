package com.pickleball.analyzer.vision

import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.tracking.BallTrackingConfig
import com.pickleball.analyzer.tracking.BallTracker
import com.pickleball.analyzer.tracking.TrackedBallState
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shared detection + tracking pipeline for live camera and recorded video.
 */
@Singleton
class BallDetectionPipeline @Inject constructor(
    private val ballDetector: BallDetector,
    private val config: BallTrackingConfig,
) {
    private val tracker = BallTracker(config)
    private var courtFilter: CourtRegionFilter? = null
    private var lastInferenceMs: Long = 0L

    var lastInferenceLatencyMs: Long = 0L
        private set
    var inferenceFps: Float = 0f
        private set

    val usesRealModel: Boolean get() = ballDetector.isRealModel

    fun setCourtCalibration(calibration: CourtCalibration?) {
        courtFilter = calibration?.let { CourtRegionFilter(it, config) }
    }

    suspend fun processFrame(
        frame: android.graphics.Bitmap,
        timestampMs: Long,
        forceInference: Boolean = false,
    ): TrackedBallState? {
        val shouldInfer = forceInference ||
            (timestampMs - lastInferenceMs) >= config.inferenceFrameIntervalMs

        val detection = if (shouldInfer) {
            lastInferenceMs = timestampMs
            val start = System.nanoTime()
            val raw = ballDetector.detect(frame, timestampMs)
            lastInferenceLatencyMs = (System.nanoTime() - start) / 1_000_000
            inferenceFps = if (lastInferenceLatencyMs > 0) {
                1000f / lastInferenceLatencyMs.toFloat()
            } else {
                0f
            }
            courtFilter?.filter(raw) ?: raw
        } else {
            null
        }

        return tracker.track(detection)
    }

    fun reset() {
        tracker.reset()
        lastInferenceMs = 0L
    }

    fun currentState(): TrackedBallState? = tracker.currentState()
}
