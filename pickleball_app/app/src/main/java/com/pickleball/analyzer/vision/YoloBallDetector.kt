package com.pickleball.analyzer.vision

import android.graphics.Bitmap
import com.pickleball.analyzer.domain.model.BallDetection

/**
 * Integration point for a custom YOLO pickleball detection model.
 * Not yet implemented — falls back to null until model is loaded.
 */
class YoloBallDetector : BallDetector {

    private var modelLoaded: Boolean = false

    fun loadModel(assetPath: String): Boolean {
        // TODO: Load TFLite / ONNX YOLO model trained on pickleballs
        modelLoaded = false
        return modelLoaded
    }

    override fun detect(frame: Bitmap, timestampMs: Long): BallDetection? {
        if (!modelLoaded) return null
        // TODO: Run inference, parse bounding boxes, return best ball detection
        return null
    }
}
