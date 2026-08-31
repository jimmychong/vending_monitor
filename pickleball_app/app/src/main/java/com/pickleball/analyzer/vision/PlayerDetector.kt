package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BoundingBox
import com.pickleball.analyzer.domain.model.PlayerDetection

interface PlayerDetector {
    fun detect(frame: Bitmap, timestampMs: Long): List<PlayerDetection>
}
