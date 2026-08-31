package com.pickleball.analyzer.analysis

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FrameExtractor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun extractFrames(
        videoUri: Uri,
        intervalMs: Long,
    ): List<Pair<Long, Bitmap>> {
        val retriever = MediaMetadataRetriever()
        val frames = mutableListOf<Pair<Long, Bitmap>>()
        try {
            retriever.setDataSource(context, videoUri)
            val durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION,
            )?.toLongOrNull() ?: return emptyList()

            var timeMs = 0L
            while (timeMs <= durationMs) {
                val frame = retriever.getFrameAtTime(
                    timeMs * 1000,
                    MediaMetadataRetriever.OPTION_CLOSEST,
                )
                if (frame != null) {
                    frames.add(timeMs to frame)
                }
                timeMs += intervalMs
            }
        } finally {
            retriever.release()
        }
        return frames
    }

    fun getVideoDurationMs(videoUri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, videoUri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }
    }
}
