package com.pickleball.analyzer.tracking

import com.pickleball.analyzer.domain.model.TrackingStatus

data class TrackedBallState(
    val normalizedX: Float,
    val normalizedY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val confidence: Float,
    val timestampMs: Long,
    val trackingStatus: TrackingStatus,
    val missedFrames: Int,
    val trackingConfidence: Float,
)

/** @deprecated Use [TrackedBallState] — kept for gradual migration */
data class TrackedBall(
    val imageX: Float,
    val imageY: Float,
    val confidence: Float,
    val timestampMs: Long,
    val trackingConfidence: Float,
    val trackingStatus: TrackingStatus = TrackingStatus.DETECTED,
)

fun TrackedBallState.toLegacyTrackedBall(imageWidth: Int, imageHeight: Int): TrackedBall =
    TrackedBall(
        imageX = normalizedX * imageWidth,
        imageY = normalizedY * imageHeight,
        confidence = confidence,
        timestampMs = timestampMs,
        trackingConfidence = trackingConfidence,
        trackingStatus = trackingStatus,
    )
