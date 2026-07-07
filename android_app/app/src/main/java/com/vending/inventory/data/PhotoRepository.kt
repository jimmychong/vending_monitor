package com.vending.inventory.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Persists captured shelf photos to app-internal storage (offline, no backend). */
@Singleton
class PhotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
  private val captureDir: File
    get() = File(context.filesDir, "captures").apply { mkdirs() }

  /** Returns a new file path for the next camera capture. */
  fun createPhotoFile(): File = File(captureDir, "shelf_${System.currentTimeMillis()}.jpg")

  fun listCaptures(): List<File> =
      captureDir
          .listFiles()
          ?.filter { it.extension == "jpg" }
          ?.sortedByDescending { it.lastModified() }
          .orEmpty()
}
