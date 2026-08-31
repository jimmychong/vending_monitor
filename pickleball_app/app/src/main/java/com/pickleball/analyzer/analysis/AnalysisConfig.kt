package com.pickleball.analyzer.analysis

data class AnalysisConfig(
    val frameIntervalMs: Long = 100L,
    val directionChangeThreshold: Float = 0.08f,
    val minShotIntervalMs: Long = 800L,
)
