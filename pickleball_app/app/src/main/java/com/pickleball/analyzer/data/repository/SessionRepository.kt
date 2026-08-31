package com.pickleball.analyzer.data.repository

import android.content.Context
import android.net.Uri
import com.pickleball.analyzer.data.local.SessionDao
import com.pickleball.analyzer.data.local.toDomain
import com.pickleball.analyzer.data.local.toEntity
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.GameSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao,
    @ApplicationContext private val context: Context,
) {
    val sessions: Flow<List<GameSession>> = sessionDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getSession(id: Long): GameSession? =
        sessionDao.getById(id)?.toDomain()

    suspend fun createSession(
        videoUri: Uri,
        durationMs: Long,
        calibration: CourtCalibration?,
    ): Long {
        val session = GameSession(
            videoUri = videoUri.toString(),
            recordedAtMs = System.currentTimeMillis(),
            durationMs = durationMs,
            calibration = calibration,
            analysisResult = null,
        )
        return sessionDao.insert(session.toEntity())
    }

    suspend fun updateSession(session: GameSession) {
        sessionDao.update(session.toEntity())
    }

    fun getRecordingsDir(): File {
        val dir = File(context.filesDir, "recordings")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
