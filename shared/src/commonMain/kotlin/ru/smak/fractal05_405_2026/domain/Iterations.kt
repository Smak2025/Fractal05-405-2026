package ru.smak.fractal05_405_2026.domain

import kotlin.math.log2
import kotlin.math.roundToInt

object Iterations {
    private const val BASE_SPAN = 3.0
    private const val BASE_COUNT = 200
    private const val STEP = 60.0
    private const val MIN_COUNT = 100
    private const val MAX_COUNT = 2000

    fun forPlane(plane: Plane): Int {
        val span = plane.xMax - plane.xMin
        if (!span.isFinite() || span <= 0.0) return BASE_COUNT
        val count = BASE_COUNT + STEP * log2(BASE_SPAN / span)
        if (!count.isFinite()) return MAX_COUNT
        return count.roundToInt().coerceIn(MIN_COUNT, MAX_COUNT)
    }
}