package com.pickleball.analyzer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pickleball.analyzer.domain.model.CourtModel
import com.pickleball.analyzer.domain.model.CourtPosition
import com.pickleball.analyzer.domain.model.TrajectoryPoint

@Composable
fun MiniCourtMap(
    ballPosition: CourtPosition?,
    playerPosition: CourtPosition?,
    trajectory: List<TrajectoryPoint>,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    courtModel: CourtModel = CourtModel(),
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 2f)
        val lineColor = Color.White.copy(alpha = 0.7f)
        val kitchenColor = Color.Yellow.copy(alpha = 0.3f)

        // Court outline
        drawRect(color = lineColor, style = stroke, size = Size(w, h))

        // Kitchen lines
        val kitchenNearY = courtModel.kitchenLineNear * h
        val kitchenFarY = courtModel.kitchenLineFar * h
        drawRect(
            color = kitchenColor,
            topLeft = Offset(0f, kitchenNearY),
            size = Size(w, kitchenFarY - kitchenNearY),
        )
        drawLine(lineColor, Offset(0f, kitchenNearY), Offset(w, kitchenNearY), strokeWidth = 1.5f)
        drawLine(lineColor, Offset(0f, kitchenFarY), Offset(w, kitchenFarY), strokeWidth = 1.5f)

        // Net
        val netY = courtModel.netPosition * h
        drawLine(Color.Gray, Offset(0f, netY), Offset(w, netY), strokeWidth = 2f)

        // Center line
        drawLine(lineColor, Offset(w / 2, 0f), Offset(w / 2, h), strokeWidth = 1f)

        // Trajectory
        if (trajectory.size >= 2) {
            val recent = trajectory.takeLast(10)
            val path = Path()
            recent.forEachIndexed { i, pt ->
                val x = pt.courtX * w
                val y = pt.courtY * h
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = Color.Cyan, style = Stroke(width = 2f))
        }

        // Player
        playerPosition?.let {
            drawCircle(
                color = Color.Blue,
                radius = 5f,
                center = Offset(it.x * w, it.y * h),
            )
        }

        // Ball
        ballPosition?.let {
            drawCircle(
                color = Color.Yellow,
                radius = 4f,
                center = Offset(it.x * w, it.y * h),
            )
        }
    }
}
