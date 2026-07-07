package com.vending.inventory.ui.navigation

object Routes {
  const val CAMERA = "camera"
  const val RESULTS = "results/{imagePath}"

  fun results(imagePath: String): String = "results/${encodeImagePath(imagePath)}"

  fun decodeImagePath(encoded: String): String = java.net.URLDecoder.decode(encoded, "UTF-8")

  private fun encodeImagePath(path: String): String = java.net.URLEncoder.encode(path, "UTF-8")
}
