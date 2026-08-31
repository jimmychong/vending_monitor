package com.pickleball.analyzer.analysis

import android.net.Uri
import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.AnalysisResult
import com.pickleball.analyzer.domain.model.BallTrajectory
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.ShotType
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.pickleball.analyzer.tracking.BallSpeedEstimator
import com.pickleball.analyzer.tracking.BallTracker
import com.pickleball.analyzer.vision.BallDetector
import com.pickleball.analyzer.vision.HeuristicShotClassifier
import com.pickleball.analyzer.vision.PlayerDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

enum class AnalysisStage {
    EXTRACTING_FRAMES,
    BALL_DETECTION,
    PLAYER_DETECTION,
    SHOT_DETECTION,
    SPEED_ESTIMATION,
    COMPLETE,
}

@Singleton
class VideoAnalyzer @Inject constructor(
    private val frameExtractor: FrameExtractor,
    private val ballDetector: BallDetector,
    private val playerDetector: PlayerDetector,
    private val config: AnalysisConfig,
) {
    suspend fun analyze(
        videoUri: Uri,
        calibration: CourtCalibration,
        onProgress: (AnalysisStage, Float) -> Unit = { _, _ -> },
    ): AnalysisResult = withContext(Dispatchers.Default) {
        onProgress(AnalysisStage.EXTRACTING_FRAMES, 0f)
        val frames = frameExtractor.extractFrames(videoUri, config.frameIntervalMs)
        val durationMs = frameExtractor.getVideoDurationMs(videoUri)

        val transformer = CourtCoordinateTransformer(calibration)
        val ballTracker = BallTracker()
        val speedEstimator = BallSpeedEstimator(transformer)
        val shotClassifier = HeuristicShotClassifier()
        val shotDetector = ShotDetector(transformer, speedEstimator, shotClassifier, config)

        val trajectoryPoints = mutableListOf<TrajectoryPoint>()
        val allPlayerDetections = mutableListOf<com.pickleball.analyzer.domain.model.PlayerDetection>()

        frames.forEachIndexed { index, (timestampMs, bitmap) ->
            onProgress(
                AnalysisStage.BALL_DETECTION,
                index.toFloat() / frames.size,
            )

            val detection = ballDetector.detect(bitmap, timestampMs)
            val tracked = ballTracker.track(detection)

            if (tracked != null) {
                val court = transformer.imageToCourt(tracked.imageX, tracked.imageY)
                trajectoryPoints.add(
                    TrajectoryPoint(
                        imageX = tracked.imageX,
                        imageY = tracked.imageY,
                        courtX = court.x,
                        courtY = court.y,
                        timestampMs = tracked.timestampMs,
                    ),
                )
            }

            onProgress(
                AnalysisStage.PLAYER_DETECTION,
                index.toFloat() / frames.size,
            )
            allPlayerDetections.addAll(playerDetector.detect(bitmap, timestampMs))
            bitmap.recycle()
        }

        onProgress(AnalysisStage.SHOT_DETECTION, 0.5f)
        val shots = shotDetector.detectShots(trajectoryPoints, allPlayerDetections)

        onProgress(AnalysisStage.SPEED_ESTIMATION, 0.8f)
        val speeds = shots.map { it.estimatedSpeedKmh }
        val avgSpeed = if (speeds.isNotEmpty()) speeds.average().toFloat() else 0f
        val maxSpeed = speeds.maxOrNull() ?: 0f

        onProgress(AnalysisStage.COMPLETE, 1f)

        AnalysisResult(
            videoUri = videoUri.toString(),
            shots = shots,
            ballTrajectory = BallTrajectory(trajectoryPoints),
            playerPositions = allPlayerDetections,
            totalShots = shots.size,
            averageSpeedKmh = avgSpeed,
            maxSpeedKmh = maxSpeed,
            forehandCount = shots.count { it.shotType == ShotType.FOREHAND },
            backhandCount = shots.count { it.shotType == ShotType.BACKHAND },
            serveCount = shots.count { it.shotType == ShotType.SERVE },
            durationMs = durationMs,
        )
    }
}
