package com.pickleball.analyzer.vision

import android.content.Context
import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BallDetection
import com.pickleball.analyzer.tracking.BallTrackingConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * YOLO pickleball detector using TensorFlow Lite (Apache 2.0).
 *
 * TODO: TRAIN REAL MODEL — place `pickleball_detector.tflite` in assets/models/
 *
 * Expects Ultralytics YOLOv8 TFLite export with NMS (output [1, N, 6]).
 */
@Singleton
class YoloBallDetector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val config: BallTrackingConfig,
) : BallDetector {

    override val isRealModel: Boolean get() = interpreter != null

    private var interpreter: Interpreter? = null
    private var inputSize: Int = DEFAULT_INPUT_SIZE
    private val inferenceMutex = Mutex()

    init {
        initialize()
    }

    fun initialize(): Boolean {
        return try {
            val buffer = loadModelFile(MODEL_ASSET_PATH)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(buffer, options)
            true
        } catch (_: Exception) {
            interpreter = null
            false
        }
    }

    override suspend fun detect(frame: Bitmap, timestampMs: Long): BallDetection? =
        withContext(Dispatchers.Default) {
            inferenceMutex.withLock {
                val tflite = interpreter ?: return@withContext null
                runInference(tflite, frame, timestampMs)
            }
        }

    private fun runInference(
        tflite: Interpreter,
        frame: Bitmap,
        timestampMs: Long,
    ): BallDetection? {
        val inputBuffer = preprocess(frame, inputSize)
        val outputShape = tflite.getOutputTensor(0).shape()
        val output = Array(outputShape[0]) {
            Array(outputShape[1]) { FloatArray(outputShape[2]) }
        }
        tflite.run(inputBuffer, output)

        return parseYoloOutput(output[0], timestampMs)
    }

    private fun parseYoloOutput(detections: Array<FloatArray>, timestampMs: Long): BallDetection? {
        var bestConf = config.minDetectionConfidence
        var bestCx = 0f
        var bestCy = 0f

        for (det in detections) {
            if (det.size < 6) continue
            val x1 = det[0]
            val y1 = det[1]
            val x2 = det[2]
            val y2 = det[3]
            val conf = det[4]
            val classId = det[5].toInt()

            if (classId != PICKLEBALL_CLASS_ID) continue
            if (conf < bestConf) continue

            bestConf = conf
            bestCx = ((x1 + x2) / 2f) / inputSize
            bestCy = ((y1 + y2) / 2f) / inputSize
        }

        if (bestConf <= config.minDetectionConfidence) return null

        return BallDetection(
            x = bestCx.coerceIn(0f, 1f),
            y = bestCy.coerceIn(0f, 1f),
            confidence = bestConf.coerceIn(0f, 1f),
            timestampMs = timestampMs,
        )
    }

    private fun preprocess(bitmap: Bitmap, size: Int): ByteBuffer {
        val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)
        val buffer = ByteBuffer.allocateDirect(size * size * 3 * 4)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(size * size)
        scaled.getPixels(pixels, 0, size, 0, 0, size, size)
        if (scaled != bitmap) scaled.recycle()

        for (pixel in pixels) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 255f)
            buffer.putFloat(((pixel shr 8) and 0xFF) / 255f)
            buffer.putFloat((pixel and 0xFF) / 255f)
        }
        buffer.rewind()
        return buffer
    }

    private fun loadModelFile(assetPath: String): MappedByteBuffer {
        val fd = context.assets.openFd(assetPath)
        FileInputStream(fd.fileDescriptor).use { input ->
            return input.channel.map(
                FileChannel.MapMode.READ_ONLY,
                fd.startOffset,
                fd.declaredLength,
            )
        }
    }

    companion object {
        const val MODEL_ASSET_PATH = "models/pickleball_detector.tflite"
        const val PICKLEBALL_CLASS_ID = 0
        const val DEFAULT_INPUT_SIZE = 960
    }
}
