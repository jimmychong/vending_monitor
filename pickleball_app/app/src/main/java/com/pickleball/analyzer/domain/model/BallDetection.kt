package com.pickleball.analyzer.domain.model

data class BallDetection(
    val x: Float,
    val y: Float,
    val confidence: Float,
    val timestampMs: Long,
)
