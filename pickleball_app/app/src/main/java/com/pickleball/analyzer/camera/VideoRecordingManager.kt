package com.pickleball.analyzer.camera

import android.content.Context
import android.net.Uri
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import com.pickleball.analyzer.data.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRecordingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionRepository: SessionRepository,
) {
    private var activeRecording: Recording? = null
    private var recordingStartMs: Long = 0L

    fun createVideoCapture(): VideoCapture<Recorder> {
        val recorder = Recorder.Builder()
            .setQualitySelector(
                QualitySelector.from(
                    Quality.FHD,
                    QualitySelector.FALLBACK_STRATEGY_LOWER,
                ),
            )
            .build()
        return VideoCapture.withOutput(recorder)
    }

    fun startRecording(
        videoCapture: VideoCapture<Recorder>,
        executor: Executor,
        onStarted: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val outputFile = createOutputFile()
        val outputOptions = FileOutputOptions.Builder(outputFile).build()

        activeRecording = videoCapture.output
            .prepareRecording(context, outputOptions)
            .start(executor) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> {
                        recordingStartMs = System.currentTimeMillis()
                        onStarted()
                    }
                    is VideoRecordEvent.Finalize -> {
                        if (event.hasError()) {
                            onError("Recording error: ${event.error}")
                        }
                    }
                    else -> Unit
                }
            }
    }

    fun stopRecording(onComplete: (Uri, Long) -> Unit) {
        val durationMs = System.currentTimeMillis() - recordingStartMs
        val recording = activeRecording
        activeRecording = null
        recording?.close()

        val dir = sessionRepository.getRecordingsDir()
        val latestFile = dir.listFiles()
            ?.maxByOrNull { it.lastModified() }

        if (latestFile != null) {
            onComplete(Uri.fromFile(latestFile), durationMs)
        }
    }

    private fun createOutputFile(): File {
        val dir = sessionRepository.getRecordingsDir()
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(dir, "pickleball_$timestamp.mp4")
    }

    fun mainExecutor(): Executor = ContextCompat.getMainExecutor(context)
}
