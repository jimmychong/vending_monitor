package com.pickleball.analyzer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pickleball.analyzer.domain.model.AnalysisResult
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.GameSession

@Entity(tableName = "game_sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val videoUri: String,
    val recordedAtMs: Long,
    val durationMs: Long,
    val calibrationJson: CourtCalibration?,
    val analysisJson: AnalysisResult?,
)

fun SessionEntity.toDomain(): GameSession = GameSession(
    id = id,
    videoUri = videoUri,
    recordedAtMs = recordedAtMs,
    durationMs = durationMs,
    calibration = calibrationJson,
    analysisResult = analysisJson,
)

fun GameSession.toEntity(): SessionEntity = SessionEntity(
    id = id,
    videoUri = videoUri,
    recordedAtMs = recordedAtMs,
    durationMs = durationMs,
    calibrationJson = calibration,
    analysisJson = analysisResult,
)
