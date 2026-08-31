package com.pickleball.analyzer.vision

import com.pickleball.analyzer.domain.model.CourtPosition
import com.pickleball.analyzer.domain.model.PlayerDetection
import com.pickleball.analyzer.domain.model.ShotType
import com.pickleball.analyzer.domain.model.TrajectoryPoint

interface ShotClassifier {
    fun classify(
        player: PlayerDetection?,
        ballCourtPosition: CourtPosition,
        trajectory: List<TrajectoryPoint>,
        timestampMs: Long,
    ): ShotType
}

/**
 * Heuristic shot classifier. Structured for future ML replacement.
 */
class HeuristicShotClassifier : ShotClassifier {

    override fun classify(
        player: PlayerDetection?,
        ballCourtPosition: CourtPosition,
        trajectory: List<TrajectoryPoint>,
        timestampMs: Long,
    ): ShotType {
        if (timestampMs < SERVE_WINDOW_MS && ballCourtPosition.y > 0.85f) {
            return ShotType.SERVE
        }

        // Simple heuristic: ball on right half of court → forehand (right-handed baseline view)
        return if (ballCourtPosition.x >= 0.5f) {
            ShotType.FOREHAND
        } else {
            ShotType.BACKHAND
        }
    }

    companion object {
        private const val SERVE_WINDOW_MS = 2000L
    }
}
