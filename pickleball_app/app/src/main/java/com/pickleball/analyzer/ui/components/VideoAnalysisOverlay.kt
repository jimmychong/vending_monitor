package com.pickleball.analyzer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pickleball.analyzer.domain.model.CourtPosition
import com.pickleball.analyzer.domain.model.ShotEvent
import com.pickleball.analyzer.domain.model.ShotType
import com.pickleball.analyzer.domain.model.TrajectoryPoint
import com.pickleball.analyzer.domain.model.displayLabel

@Composable
fun VideoAnalysisOverlay(
    currentTimestampMs: Long,
    shots: List<ShotEvent>,
    trajectory: List<TrajectoryPoint>,
    activeShot: ShotEvent?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val recentTrajectory = trajectory.filter {
                it.timestampMs <= currentTimestampMs &&
                    it.timestampMs >= currentTimestampMs - 2000
            }

            if (recentTrajectory.size >= 2) {
                val path = Path()
                recentTrajectory.forEachIndexed { i, pt ->
                    if (i == 0) {
                        path.moveTo(pt.imageX, pt.imageY)
                    } else {
                        path.lineTo(pt.imageX, pt.imageY)
                    }
                }
                drawPath(
                    path = path,
                    color = Color.Cyan.copy(alpha = 0.8f),
                    style = Stroke(width = 4f),
                )
            }

            val currentBall = trajectory.lastOrNull { it.timestampMs <= currentTimestampMs }
            currentBall?.let {
                val color = when (it.trackingStatus) {
                    com.pickleball.analyzer.domain.model.TrackingStatus.DETECTED -> Color.Yellow
                    com.pickleball.analyzer.domain.model.TrackingStatus.PREDICTED -> Color.Cyan
                    com.pickleball.analyzer.domain.model.TrackingStatus.LOST -> Color.Red
                }
                drawCircle(
                    color = color,
                    radius = 12f,
                    center = Offset(it.imageX, it.imageY),
                )
            }

            activeShot?.let { shot ->
                drawCircle(
                    color = Color.Red.copy(alpha = 0.6f),
                    radius = 20f,
                    center = Offset(shot.imageX, shot.imageY),
                )
            }
        }

        activeShot?.let { shot ->
            ShotLabel(
                shotType = shot.shotType,
                speedKmh = shot.estimatedSpeedKmh,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp),
            )
        }

        val currentCourt = trajectory.lastOrNull { it.timestampMs <= currentTimestampMs }
        MiniCourtMap(
            ballPosition = currentCourt?.let { CourtPosition(it.courtX, it.courtY) },
            playerPosition = CourtPosition(0.5f, 0.85f),
            trajectory = trajectory.filter { it.timestampMs <= currentTimestampMs },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
        )
    }
}

@Composable
fun ShotLabel(
    shotType: ShotType,
    speedKmh: Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "${shotType.displayLabel()}\nEST. ${"%.0f".format(speedKmh)} KM/H",
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = Color.White,
        ),
    )
}

fun findActiveShot(shots: List<ShotEvent>, timestampMs: Long): ShotEvent? {
    return shots.lastOrNull {
        timestampMs in it.timestampMs..(it.timestampMs + 1500)
    }
}
