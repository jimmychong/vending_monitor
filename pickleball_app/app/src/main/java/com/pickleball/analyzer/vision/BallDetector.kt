package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BallDetection

interface BallDetector {
    suspend fun detect(frame: Bitmap, timestampMs: Long): BallDetection?

    /** Whether this detector uses a real trained model (vs mock). */
    val isRealModel: Boolean get() = false
}
