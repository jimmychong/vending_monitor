package com.pickleball.analyzer.domain.model

/**
 * Ball detection in **normalized image coordinates** (0..1).
 * x=0 is left edge, y=0 is top edge.
 */
data class BallDetection(
    val x: Float,
    val y: Float,
    val confidence: Float,
    val timestampMs: Long,
) {
    init {
        require(x in 0f..1f && y in 0f..1f) {
            "BallDetection coordinates must be normalized 0..1, got ($x, $y)"
        }
    }
}
