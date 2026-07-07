package com.vending.inventory.domain

import com.vending.inventory.domain.model.DetectedItem
import com.vending.inventory.domain.model.ShelfSection
import com.vending.inventory.domain.model.TextBlock

/**
 * MVP counting heuristic: group OCR text by vertical position into shelf rows,
 * then count price tags (e.g. $1.50) as a proxy for visible product quantity.
 */
object InventoryCounter {

  private val priceRegex = Regex("""\$?\d+\.\d{2}""")

  fun groupIntoSections(
      blocks: List<TextBlock>,
      sectionCount: Int = 3,
  ): List<ShelfSection> {
    if (blocks.isEmpty()) return emptyList()

    val minY = blocks.minOf { it.boundingBox.top }
    val maxY = blocks.maxOf { it.boundingBox.bottom }
    val height = maxY - minY

    if (height <= 0) {
      return listOf(buildSection(blocks, sectionIndex = 1))
    }

    // Divide image height into horizontal bands — each band ≈ one shelf row
    val bandHeight = height / sectionCount.toFloat()

    return (0 until sectionCount).mapNotNull { index ->
      val bandTop = minY + index * bandHeight
      val bandBottom =
          if (index == sectionCount - 1) {
            maxY + 1f
          } else {
            minY + (index + 1) * bandHeight
          }

      val inBand =
          blocks.filter { block ->
            val centerY = (block.boundingBox.top + block.boundingBox.bottom) / 2f
            centerY >= bandTop && centerY < bandBottom
          }

      if (inBand.isEmpty()) null else buildSection(inBand, sectionIndex = index + 1)
    }
  }

  private fun buildSection(blocks: List<TextBlock>, sectionIndex: Int): ShelfSection {
    val items =
        blocks.map { block ->
          DetectedItem(
              text = block.text.trim(),
              boundingBox = block.boundingBox,
              isPrice = priceRegex.containsMatchIn(block.text),
          )
        }

    // Prefer price-tag count; fall back to non-trivial text labels
    val priceCount = items.count { it.isPrice }
    val count =
        if (priceCount > 0) {
          priceCount
        } else {
          items.count { it.text.length >= 2 }
        }

    return ShelfSection(
        sectionIndex = sectionIndex,
        label = "Shelf Row $sectionIndex",
        items = items,
        count = count,
    )
  }
}
