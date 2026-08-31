package com.pickleball.analyzer.presentation.calibration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pickleball.analyzer.domain.model.CourtCalibration
import com.pickleball.analyzer.domain.model.CourtPoint

private data class DraggableCorner(
    val label: String,
    val normalizedX: Float,
    val normalizedY: Float,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrationScreen(
    onNavigateBack: () -> Unit,
    onConfirm: () -> Unit,
    viewModel: CalibrationViewModel = hiltViewModel(),
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var corners by remember {
        mutableStateOf(
            listOf(
                DraggableCorner("Near Left", 0.15f, 0.75f),
                DraggableCorner("Near Right", 0.85f, 0.75f),
                DraggableCorner("Far Left", 0.25f, 0.25f),
                DraggableCorner("Far Right", 0.75f, 0.25f),
            ),
        )
    }
    var draggingIndex by remember { mutableStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Court Calibration") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Text(
                text = "Select the four corners of the court.",
                modifier = Modifier.padding(16.dp),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { canvasSize = it },
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(canvasSize) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    draggingIndex = corners.indexOfFirst { corner ->
                                        val cx = corner.normalizedX * canvasSize.width
                                        val cy = corner.normalizedY * canvasSize.height
                                        (offset - Offset(cx, cy)).getDistance() < 60f
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (draggingIndex >= 0 && canvasSize.width > 0) {
                                        val nx = (change.position.x / canvasSize.width)
                                            .coerceIn(0.05f, 0.95f)
                                        val ny = (change.position.y / canvasSize.height)
                                            .coerceIn(0.05f, 0.95f)
                                        corners = corners.toMutableList().also {
                                            it[draggingIndex] = it[draggingIndex].copy(
                                                normalizedX = nx,
                                                normalizedY = ny,
                                            )
                                        }
                                    }
                                },
                                onDragEnd = { draggingIndex = -1 },
                                onDragCancel = { draggingIndex = -1 },
                            )
                        },
                ) {
                    val w = size.width
                    val h = size.height

                    // Court outline
                    val points = corners.map {
                        Offset(it.normalizedX * w, it.normalizedY * h)
                    }
                    for (i in points.indices) {
                        val next = points[(i + 1) % points.size]
                        drawLine(Color.Green, points[i], next, strokeWidth = 3f)
                    }

                    corners.forEachIndexed { index, corner ->
                        val center = Offset(corner.normalizedX * w, corner.normalizedY * h)
                        drawCircle(
                            color = if (index == draggingIndex) Color.Yellow else Color.Red,
                            radius = 24f,
                            center = center,
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (canvasSize.width > 0) {
                        val cal = CourtCalibration(
                            nearLeft = CourtPoint(
                                corners[0].normalizedX * canvasSize.width,
                                corners[0].normalizedY * canvasSize.height,
                            ),
                            nearRight = CourtPoint(
                                corners[1].normalizedX * canvasSize.width,
                                corners[1].normalizedY * canvasSize.height,
                            ),
                            farLeft = CourtPoint(
                                corners[2].normalizedX * canvasSize.width,
                                corners[2].normalizedY * canvasSize.height,
                            ),
                            farRight = CourtPoint(
                                corners[3].normalizedX * canvasSize.width,
                                corners[3].normalizedY * canvasSize.height,
                            ),
                            imageWidth = canvasSize.width,
                            imageHeight = canvasSize.height,
                        )
                        viewModel.saveCalibration(cal)
                        onConfirm()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text("Confirm")
            }
        }
    }
}
