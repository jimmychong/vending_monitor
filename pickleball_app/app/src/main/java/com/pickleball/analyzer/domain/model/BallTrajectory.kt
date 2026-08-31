package com.pickleball.analyzer.domain.model

data class CourtPosition(
    val x: Float,
    val y: Float,
)

data class TrajectoryPoint(
    val imageX: Float,
    val imageY: Float,
    val courtX: Float,
    val courtY: Float,
    val timestampMs: Long,
    val trackingStatus: TrackingStatus = TrackingStatus.DETECTED,
)

data class BallTrajectory(
    val points: List<TrajectoryPoint>,
) {
    val landingPoint: TrajectoryPoint?
        get() = points.maxByOrNull { it.timestampMs }
}
