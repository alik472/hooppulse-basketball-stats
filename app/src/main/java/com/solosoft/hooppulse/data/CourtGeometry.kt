package com.solosoft.hooppulse.data

import kotlin.math.hypot

/**
 * Pure geometry for the interactive half-court canvas.
 * Normalized coordinates: x in [0, 1] (left sideline to right sideline),
 * y in [0, 1] (baseline at top = 0f, half-court line at bottom = 1f).
 * Rim sits at (0.50f, 0.135f).
 */
object CourtGeometry {
    const val RIM_X = 0.50f
    const val RIM_Y = 0.135f
    const val ASPECT_RATIO = 1.12f // width / height of half-court visual

    const val PAINT_LEFT = 0.34f
    const val PAINT_RIGHT = 0.66f
    const val PAINT_BOTTOM = 0.43f

    const val CORNER_LEFT_X = 0.085f
    const val CORNER_RIGHT_X = 0.915f
    const val CORNER_STRAIGHT_Y = 0.29f
    const val THREE_ARC_RADIUS = 0.435f

    fun classifyZone(x: Float, y: Float): ShotZone {
        val cx = x.coerceIn(0f, 1f)
        val cy = y.coerceIn(0f, 1f)

        // Corner 3s (straight sideline segments near baseline)
        if (cy <= CORNER_STRAIGHT_Y && (cx <= CORNER_LEFT_X || cx >= CORNER_RIGHT_X)) {
            return ShotZone.THREE_POINT
        }

        // Aspect-corrected radial distance from rim
        val dx = (cx - RIM_X) * ASPECT_RATIO
        val dy = cy - RIM_Y
        val dist = hypot(dx, dy)
        if (dist >= THREE_ARC_RADIUS) {
            return ShotZone.THREE_POINT
        }

        // Paint / key area
        if (cx in PAINT_LEFT..PAINT_RIGHT && cy <= PAINT_BOTTOM) {
            return ShotZone.PAINT
        }

        return ShotZone.MID_RANGE
    }

    fun isThreePointer(x: Float, y: Float): Boolean = classifyZone(x, y) == ShotZone.THREE_POINT
}
