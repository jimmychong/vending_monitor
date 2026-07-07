package com.vending.inventory.data

import android.graphics.BitmapFactory
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.vending.inventory.domain.model.TextBlock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * On-device OCR via Google ML Kit Text Recognition.
 * Runs fully offline — no API key or network required.
 */
@Singleton
class OcrRepository @Inject constructor() {

  private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

  suspend fun recognizeText(imagePath: String): List<TextBlock> = suspendCoroutine { cont ->
    val bitmap = BitmapFactory.decodeFile(imagePath)
    if (bitmap == null) {
      cont.resume(emptyList())
      return@suspendCoroutine
    }

    // Rotation 0 — shelf photos are typically portrait/landscape as captured
    val image = InputImage.fromBitmap(bitmap, 0)

    recognizer
        .process(image)
        .addOnSuccessListener { visionText ->
          val blocks = mutableListOf<TextBlock>()

          // Walk ML Kit hierarchy: block → line → element; we use lines for counting
          for (textBlock in visionText.textBlocks) {
            for (line in textBlock.lines) {
              val box = line.boundingBox ?: Rect()
              val text = line.text.trim()
              if (text.isNotEmpty()) {
                blocks.add(TextBlock(text = text, boundingBox = box))
              }
            }
          }

          cont.resume(blocks)
        }
        .addOnFailureListener { cont.resume(emptyList()) }
  }
}
