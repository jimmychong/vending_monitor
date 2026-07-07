package com.vending.inventory.domain.model

import android.graphics.Rect

/** A single line of OCR-detected text with its bounding box on the image. */
data class TextBlock(
    val text: String,
    val boundingBox: Rect,
)

/** One detected label/price within a shelf row. */
data class DetectedItem(
    val text: String,
    val boundingBox: Rect,
    val isPrice: Boolean,
)

/** Aggregated inventory for one horizontal shelf band. */
data class ShelfSection(
    val sectionIndex: Int,
    val label: String,
    val items: List<DetectedItem>,
    val count: Int,
)

/** Full scan output passed from OCR + counting to the results screen. */
data class ScanResult(
    val imagePath: String,
    val sections: List<ShelfSection>,
    val totalCount: Int,
    val allTextBlocks: List<TextBlock>,
)
