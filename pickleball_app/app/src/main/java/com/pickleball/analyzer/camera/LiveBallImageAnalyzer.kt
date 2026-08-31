package com.pickleball.analyzer.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.pickleball.analyzer.data.repository.CalibrationRepository
import com.pickleball.analyzer.data.repository.LiveTrackingRepository
import com.pickleball.analyzer.tracking.TrackedBallState
import com.pickleball.analyzer.vision.BallDetectionPipeline
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveBallImageAnalyzer @Inject constructor(
    private val ballPipeline: BallDetectionPipeline,
    private val calibrationRepository: CalibrationRepository,
    private val liveTrackingRepository: LiveTrackingRepository,
) : ImageAnalysis.Analyzer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun analyze(imageProxy: ImageProxy) {
        val timestampMs = System.currentTimeMillis()
        val bitmap = imageProxy.toBitmap() ?: run {
            imageProxy.close()
            return
        }
        imageProxy.close()

        calibrationRepository.calibration.value?.let {
            ballPipeline.setCourtCalibration(it)
        }

        scope.launch {
            val tracked = ballPipeline.processFrame(bitmap, timestampMs)
            bitmap.recycle()
            publishState(tracked)
        }
    }

    private fun publishState(tracked: TrackedBallState?) {
        liveTrackingRepository.updateLiveState(
            com.pickleball.analyzer.data.repository.LiveTrackingState(
                trackedBall = tracked,
                inferenceFps = ballPipeline.inferenceFps,
                inferenceLatencyMs = ballPipeline.lastInferenceLatencyMs,
                usesRealModel = ballPipeline.usesRealModel,
            ),
        )
    }

    private fun ImageProxy.toBitmap(): Bitmap? {
        val plane = planes[0]
        val buffer = plane.buffer
        buffer.rewind()
        val pixelStride = planes[0].pixelStride
        val rowStride = planes[0].rowStride
        val rowPadding = rowStride - pixelStride * width

        val bmp = Bitmap.createBitmap(
            width + rowPadding / pixelStride,
            height,
            Bitmap.Config.ARGB_8888,
        )
        bmp.copyPixelsFromBuffer(buffer)

        val cropped = Bitmap.createBitmap(bmp, 0, 0, width, height)
        if (cropped != bmp) bmp.recycle()

        val rotation = imageInfo.rotationDegrees.toFloat()
        if (rotation == 0f) return cropped

        val matrix = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, matrix, true)
        if (rotated != cropped) cropped.recycle()
        return rotated
    }
}
