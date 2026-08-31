package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BoundingBox
import com.pickleball.analyzer.domain.model.PlayerDetection

/**
 * Mock player at near baseline center. Replace with YOLO person / MediaPipe Pose later.
 */
class MockPlayerDetector : PlayerDetector {

    override fun detect(frame: Bitmap, timestampMs: Long): List<PlayerDetection> {
        val w = frame.width.toFloat()
        val h = frame.height.toFloat()
        val boxWidth = w * 0.12f
        val boxHeight = h * 0.35f
        val centerX = w * 0.5f
        val centerY = h * 0.78f

        return listOf(
            PlayerDetection(
                boundingBox = BoundingBox(
                    left = centerX - boxWidth / 2,
                    top = centerY - boxHeight,
                    right = centerX + boxWidth / 2,
                    bottom = centerY,
                ),
                centerX = centerX,
                centerY = centerY,
                confidence = 0.8f,
                timestampMs = timestampMs,
                playerId = 0,
            ),
        )
    }
}
