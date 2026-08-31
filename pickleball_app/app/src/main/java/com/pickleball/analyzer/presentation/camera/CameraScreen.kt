package com.pickleball.analyzer.presentation.camera

import android.Manifest
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.camera.video.VideoCapture
import androidx.camera.video.Recorder
import com.pickleball.analyzer.domain.model.TrackingStatus
import com.pickleball.analyzer.ui.components.DebugTrackingOverlay
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onNavigateBack: () -> Unit,
    onNavigateCalibration: () -> Unit,
    onRecordingComplete: (Long) -> Unit,
    viewModel: CameraViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
        hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO),
            )
        }
    }

    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var recordingStartMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(uiState.isRecording) {
        if (uiState.isRecording) {
            recordingStartMs = System.currentTimeMillis()
            while (uiState.isRecording) {
                viewModel.updateDuration(System.currentTimeMillis() - recordingStartMs)
                delay(100)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Game") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build()
                            preview.setSurfaceProvider(previewView.getSurfaceProvider())
                            val capture = viewModel.recordingManagerInstance.createVideoCapture()
                            videoCapture = capture

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            imageAnalysis.setAnalyzer(
                                analysisExecutor,
                                viewModel.liveBallImageAnalyzer,
                            )

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    capture,
                                    imageAnalysis,
                                )
                            } catch (_: Exception) {
                                viewModel.setError("Failed to bind camera")
                            }
                        }, ContextCompat.getMainExecutor(context))
                    },
                )
            }

            // Live ball tracking overlay
            liveState.trackedBall?.let { ball ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = ball.normalizedX * size.width
                    val cy = ball.normalizedY * size.height
                    val color = when (ball.trackingStatus) {
                        TrackingStatus.DETECTED -> Color.Yellow
                        TrackingStatus.PREDICTED -> Color.Cyan
                        TrackingStatus.LOST -> Color.Red
                    }
                    drawCircle(color = color, radius = 14f, center = Offset(cx, cy))
                }
            }

            if (uiState.debugMode) {
                DebugTrackingOverlay(
                    state = liveState,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (uiState.isRecording) {
                    Text(
                        text = formatDuration(uiState.recordingDurationMs),
                        color = Color.Red,
                    )
                }

                if (!uiState.isCalibrated) {
                    Text(
                        text = "Calibrate court before recording",
                        color = Color.Yellow,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(onClick = onNavigateCalibration) {
                        Text("Calibration")
                    }

                    Button(onClick = { viewModel.toggleDebugMode() }) {
                        Text(if (uiState.debugMode) "Debug ON" else "Debug")
                    }

                    Button(
                        onClick = {
                            if (uiState.isRecording) {
                                viewModel.stopRecording(onRecordingComplete)
                            } else {
                                val capture = videoCapture
                                if (capture != null && uiState.isCalibrated) {
                                    viewModel.recordingManagerInstance.startRecording(
                                        videoCapture = capture,
                                        executor = viewModel.recordingManagerInstance.mainExecutor(),
                                        onStarted = { viewModel.onRecordingStarted() },
                                        onError = { viewModel.setError(it) },
                                    )
                                } else if (!uiState.isCalibrated) {
                                    viewModel.setError("Please calibrate the court first")
                                }
                            }
                        },
                        enabled = hasCameraPermission && hasAudioPermission,
                        colors = if (uiState.isRecording) {
                            ButtonDefaults.buttonColors(containerColor = Color.Red)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Text(if (uiState.isRecording) "Stop Recording" else "Start Recording")
                    }
                }

                uiState.error?.let { Text(text = it, color = Color.Red) }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}
