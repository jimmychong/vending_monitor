package com.pickleball.analyzer.domain.model

data class BoundingBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class PlayerDetection(
    val boundingBox: BoundingBox,
    val centerX: Float,
    val centerY: Float,
    val confidence: Float,
    val timestampMs: Long,
    val playerId: Int = 0,
)
