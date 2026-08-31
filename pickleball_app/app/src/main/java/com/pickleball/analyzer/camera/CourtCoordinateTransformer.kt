package com.pickleball.analyzer.camera

import android.graphics.Matrix
import android.graphics.PointF
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtModel
import com.pickleball.analyzer.domain.model.CourtPoint
import com.pickleball.analyzer.domain.model.CourtPosition

/**
 * Transforms between image pixel coordinates and normalized court coordinates (0..1).
 * Uses perspective (homography) via [Matrix.setPolyToPoly].
 */
class CourtCoordinateTransformer(
    private val calibration: CourtCalibration,
    private val courtModel: CourtModel = CourtModel(),
) {
    private val imageToCourtMatrix: Matrix = buildImageToCourtMatrix()
    private val courtToImageMatrix: Matrix = buildCourtToImageMatrix()

    fun imageToCourt(imageX: Float, imageY: Float): CourtPosition {
        val src = floatArrayOf(imageX, imageY)
        val dst = FloatArray(2)
        imageToCourtMatrix.mapPoints(dst, src)
        return CourtPosition(
            x = dst[0].coerceIn(0f, 1f),
            y = dst[1].coerceIn(0f, 1f),
        )
    }

    fun courtToImage(courtX: Float, courtY: Float): CourtPoint {
        val src = floatArrayOf(courtX, courtY)
        val dst = FloatArray(2)
        courtToImageMatrix.mapPoints(dst, src)
        return CourtPoint(x = dst[0], y = dst[1])
    }

    fun courtToWorldFeet(courtX: Float, courtY: Float): CourtPosition {
        return CourtPosition(
            x = courtX * courtModel.widthFeet,
            y = courtY * courtModel.lengthFeet,
        )
    }

    private fun buildImageToCourtMatrix(): Matrix {
        val src = calibration.corners.map { it.toPointF() }.toTypedArray()
        val dst = arrayOf(
            PointF(0f, 0f),
            PointF(1f, 0f),
            PointF(1f, 1f),
            PointF(0f, 1f),
        )
        val matrix = Matrix()
        matrix.setPolyToPoly(src, 0, dst, 0, 4)
        return matrix
    }

    private fun buildCourtToImageMatrix(): Matrix {
        val src = arrayOf(
            PointF(0f, 0f),
            PointF(1f, 0f),
            PointF(1f, 1f),
            PointF(0f, 1f),
        )
        val dst = calibration.corners.map { it.toPointF() }.toTypedArray()
        val matrix = Matrix()
        matrix.setPolyToPoly(src, 0, dst, 0, 4)
        return matrix
    }
}
