package com.pickleball.analyzer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pickleball.analyzer.data.repository.LiveTrackingState
import com.pickleball.analyzer.domain.model.TrackingStatus

@Composable
fun DebugTrackingOverlay(
    state: LiveTrackingState,
    modifier: Modifier = Modifier,
) {
    val ball = state.trackedBall
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.65f))
            .padding(12.dp),
    ) {
        Text("BALL", color = Color.White, fontSize = 12.sp)
        Text(
            text = buildString {
                append("Confidence: ${"%.2f".format(ball?.confidence ?: 0f)}\n")
                append("Tracking: ${ball?.trackingStatus ?: TrackingStatus.LOST}\n")
                append("Missed: ${ball?.missedFrames ?: 0}\n")
                append("Pos: ${"%.2f".format(ball?.normalizedX ?: 0f)}, ")
                append("${"%.2f".format(ball?.normalizedY ?: 0f)}")
            },
            color = trackingColor(ball?.trackingStatus),
            fontSize = 11.sp,
        )

        Text("FPS", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Text(
            text = "Inference: ${"%.0f".format(state.inferenceFps)}\n" +
                "Latency: ${state.inferenceLatencyMs} ms\n" +
                "Model: ${if (state.usesRealModel) "YOLO TFLite" else "MOCK"}",
            color = Color.Cyan,
            fontSize = 11.sp,
        )

        state.estimatedSpeedKmh?.let { speed ->
            Text("SPEED", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            Text(
                text = "Estimated: ${"%.0f".format(speed)} km/h",
                color = Color.Yellow,
                fontSize = 11.sp,
            )
        }
    }
}

private fun trackingColor(status: TrackingStatus?): Color = when (status) {
    TrackingStatus.DETECTED -> Color.Green
    TrackingStatus.PREDICTED -> Color.Yellow
    TrackingStatus.LOST, null -> Color.Red
}
