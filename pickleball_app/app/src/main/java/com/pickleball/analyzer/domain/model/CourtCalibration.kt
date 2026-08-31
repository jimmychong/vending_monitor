package com.pickleball.analyzer.domain.model

import android.graphics.PointF

data class CourtPoint(
    val x: Float,
    val y: Float,
) {
    fun toPointF(): PointF = PointF(x, y)
}

data class CourtCalibration(
    val nearLeft: CourtPoint,
    val nearRight: CourtPoint,
    val farLeft: CourtPoint,
    val farRight: CourtPoint,
    val imageWidth: Int,
    val imageHeight: Int,
) {
    val corners: List<CourtPoint>
        get() = listOf(nearLeft, nearRight, farRight, farLeft)
}
