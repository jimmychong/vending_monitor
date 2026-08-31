package com.pickleball.analyzer.domain.model

enum class ShotType {
    FOREHAND,
    BACKHAND,
    SERVE,
    UNKNOWN,
}

fun ShotType.displayLabel(): String = when (this) {
    ShotType.FOREHAND -> "Forehand"
    ShotType.BACKHAND -> "Backhand"
    ShotType.SERVE -> "Serve"
    ShotType.UNKNOWN -> "Unknown"
}
