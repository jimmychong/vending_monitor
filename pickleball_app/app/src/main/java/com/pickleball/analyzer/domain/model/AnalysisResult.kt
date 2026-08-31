package com.pickleball.analyzer.domain.model

data class ShotEvent(
    val timestampMs: Long,
    val playerId: Int,
    val shotType: ShotType,
    val ballPosition: CourtPosition,
    val imageX: Float,
    val imageY: Float,
    val estimatedSpeedKmh: Float,
)

data class AnalysisResult(
    val videoUri: String,
    val shots: List<ShotEvent>,
    val ballTrajectory: BallTrajectory,
    val playerPositions: List<PlayerDetection>,
    val totalShots: Int,
    val averageSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val forehandCount: Int,
    val backhandCount: Int,
    val serveCount: Int,
    val durationMs: Long,
)
