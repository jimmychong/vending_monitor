package com.pickleball.analyzer.analysis

import android.net.Uri
import com.pickleball.analyzer.camera.CourtCoordinateTransformer
import com.pickleball.analyzer.domain.model.AnalysisResult
import com.pickleball.analyzer.domain.model.BallTrajectory
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.ShotType
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.pickleball.analyzer.tracking.BallSpeedEstimator
import com.pickleball.analyzer.tracking.SpeedEstimationConfig
import com.pickleball.analyzer.domain.model.TrackingStatus
import com.pickleball.analyzer.vision.BallDetectionPipeline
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
    private val ballPipeline: BallDetectionPipeline,
    private val playerDetector: PlayerDetector,
    private val config: AnalysisConfig,
    private val shotConfig: ShotDetectionConfig,
    private val speedConfig: SpeedEstimationConfig,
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
        val speedEstimator = BallSpeedEstimator(transformer, speedConfig)
        val shotClassifier = HeuristicShotClassifier()
        val shotDetector = ShotDetector(transformer, speedEstimator, shotClassifier, shotConfig)

        ballPipeline.reset()
        ballPipeline.setCourtCalibration(calibration)

        val trajectoryPoints = mutableListOf<TrajectoryPoint>()
        val allPlayerDetections = mutableListOf<com.pickleball.analyzer.domain.model.PlayerDetection>()

        frames.forEachIndexed { index, (timestampMs, bitmap) ->
            onProgress(AnalysisStage.BALL_DETECTION, index.toFloat() / frames.size)

            val tracked = ballPipeline.processFrame(bitmap, timestampMs, forceInference = true)
            if (tracked != null && tracked.trackingStatus != TrackingStatus.LOST) {
                val imageX = tracked.normalizedX * bitmap.width
                val imageY = tracked.normalizedY * bitmap.height
                val court = transformer.imageToCourt(imageX, imageY)
                trajectoryPoints.add(
                    TrajectoryPoint(
                        imageX = imageX,
                        imageY = imageY,
                        courtX = court.x,
                        courtY = court.y,
                        timestampMs = tracked.timestampMs,
                        trackingStatus = tracked.trackingStatus,
                    ),
                )
            }

            onProgress(AnalysisStage.PLAYER_DETECTION, index.toFloat() / frames.size)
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
