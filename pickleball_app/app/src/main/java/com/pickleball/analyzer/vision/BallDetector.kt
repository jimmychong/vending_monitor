package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BallDetection

interface BallDetector {
    fun detect(frame: Bitmap, timestampMs: Long): BallDetection?
}
