package com.vending.inventory.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.concurrent.Executors

private const val TAG = "CameraScreen"

/**
 * Screen 1: CameraX viewfinder with a capture button.
 * Saves the JPEG to app-internal storage, then navigates to results.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onPhotoCaptured: (String) -> Unit,
    viewModel: CameraViewModel = hiltViewModel(),
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  var hasCameraPermission by remember {
    mutableStateOf(
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED,
    )
  }

  val permissionLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) {
          viewModel.onCaptureError("Camera permission is required")
        }
      }

  LaunchedEffect(Unit) {
    if (!hasCameraPermission) {
      permissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  LaunchedEffect(uiState.errorMessage) {
    uiState.errorMessage?.let { message ->
      snackbarHostState.showSnackbar(message)
      viewModel.clearError()
    }
  }

  val imageCapture = remember { ImageCapture.Builder().build() }
  val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

  Scaffold(
      topBar = {
        TopAppBar(title = { Text("Shelf Scanner") })
      },
      snackbarHost = { SnackbarHost(snackbarHostState) },
      floatingActionButton = {
        FloatingActionButton(
            onClick = {
              if (!hasCameraPermission || uiState.isCapturing) return@FloatingActionButton

              val outputFile = viewModel.createOutputFile()
              viewModel.onCaptureStarted()

              val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

              imageCapture.takePicture(
                  outputOptions,
                  cameraExecutor,
                  object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                      viewModel.onCaptureSuccess()
                      onPhotoCaptured(outputFile.absolutePath)
                    }

                    override fun onError(exception: ImageCaptureException) {
                      Log.e(TAG, "Capture failed", exception)
                      viewModel.onCaptureError("Capture failed: ${exception.message}")
                    }
                  },
              )
            },
            modifier = Modifier.navigationBarsPadding(),
        ) {
          if (uiState.isCapturing) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          } else {
            Icon(Icons.Default.CameraAlt, contentDescription = "Capture")
          }
        }
      },
  ) { padding ->
    Box(
        modifier =
            Modifier.fillMaxSize()
                .padding(padding),
    ) {
      if (hasCameraPermission) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
              PreviewView(ctx).also { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                      val cameraProvider = cameraProviderFuture.get()
                      val preview = Preview.Builder().build()
                      preview.setSurfaceProvider(previewView.getSurfaceProvider())

                      try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture,
                        )
                      } catch (e: Exception) {
                        Log.e(TAG, "Camera bind failed", e)
                        viewModel.onCaptureError("Camera unavailable")
                      }
                    },
                    ContextCompat.getMainExecutor(ctx),
                )
              }
            },
        )
      } else {
        Text(
            text = "Grant camera permission to scan shelf inventory",
            modifier = Modifier.align(Alignment.Center).padding(24.dp),
        )
      }

      Text(
          text = "Point at vending machine shelf and tap capture",
          style = MaterialTheme.typography.bodyMedium,
          modifier =
              Modifier.align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .padding(bottom = 88.dp, start = 16.dp, end = 16.dp),
          color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
