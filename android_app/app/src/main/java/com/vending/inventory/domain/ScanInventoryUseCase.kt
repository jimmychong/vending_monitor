package com.vending.inventory.domain

import com.vending.inventory.data.OcrRepository
import com.vending.inventory.domain.model.ScanResult
import javax.inject.Inject

/** Orchestrates OCR + shelf-section counting for a captured photo. */
class ScanInventoryUseCase @Inject constructor(
    private val ocrRepository: OcrRepository,
) {
  suspend operator fun invoke(imagePath: String, shelfRows: Int = 3): ScanResult {
    val textBlocks = ocrRepository.recognizeText(imagePath)
    val sections = InventoryCounter.groupIntoSections(textBlocks, sectionCount = shelfRows)
    val totalCount = sections.sumOf { it.count }

    return ScanResult(
        imagePath = imagePath,
        sections = sections,
        totalCount = totalCount,
        allTextBlocks = textBlocks,
    )
  }
}
