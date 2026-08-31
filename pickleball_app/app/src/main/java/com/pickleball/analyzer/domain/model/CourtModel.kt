package com.pickleball.analyzer.domain.model

/**
 * Standard pickleball court dimensions in feet.
 * Coordinates are normalized 0..1 where (0,0) is near-left and (1,1) is far-right.
 */
data class CourtModel(
    val widthFeet: Float = WIDTH_FEET,
    val lengthFeet: Float = LENGTH_FEET,
    val kitchenDepthFeet: Float = KITCHEN_DEPTH_FEET,
    val netPosition: Float = NET_POSITION,
) {
    val kitchenLineNear: Float get() = netPosition - (kitchenDepthFeet / lengthFeet) / 2f
    val kitchenLineFar: Float get() = netPosition + (kitchenDepthFeet / lengthFeet) / 2f

    companion object {
        const val WIDTH_FEET = 20f
        const val LENGTH_FEET = 44f
        const val KITCHEN_DEPTH_FEET = 7f
        const val NET_POSITION = 0.5f
    }
}
