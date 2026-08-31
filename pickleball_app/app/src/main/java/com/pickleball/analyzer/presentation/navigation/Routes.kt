package com.pickleball.analyzer.presentation.navigation

object Routes {
    const val HOME = "home"
    const val CAMERA = "camera"
    const val CALIBRATION = "calibration"
    const val ANALYSIS = "analysis/{sessionId}"
    const val RESULTS = "results/{sessionId}"

    fun analysis(sessionId: Long) = "analysis/$sessionId"
    fun results(sessionId: Long) = "results/$sessionId"
}
