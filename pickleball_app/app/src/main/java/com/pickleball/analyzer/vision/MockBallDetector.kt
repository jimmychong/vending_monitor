package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BallDetection
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generates synthetic ball positions for end-to-end pipeline testing.
 * Replace with [YoloBallDetector] when a trained model is available.
 */
class MockBallDetector : BallDetector {

    override fun detect(frame: Bitmap, timestampMs: Long): BallDetection? {
        val t = timestampMs / 1000.0
        val cycle = (t % RALLY_DURATION_SEC) / RALLY_DURATION_SEC

        // Simulate ball moving across court in a sine arc
        val x = (0.15 + cycle * 0.7).toFloat().coerceIn(0f, 1f)
        val y = (0.3 + 0.4 * sin(cycle * PI * 2).toFloat()).coerceIn(0f, 1f)

        // Occasional missed frames (~10%)
        if ((timestampMs / FRAME_MS) % 11 == 0L) return null

        return BallDetection(
            x = x * frame.width,
            y = y * frame.height,
            confidence = 0.75f,
            timestampMs = timestampMs,
        )
    }

    companion object {
        private const val RALLY_DURATION_SEC = 3.0
        private const val FRAME_MS = 100L
    }
}
