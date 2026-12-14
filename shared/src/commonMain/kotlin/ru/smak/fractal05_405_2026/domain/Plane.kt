package ru.smak.fractal05_405_2026.domain

data class Plane(
    var xMin: Double,
    var xMax: Double,
    var yMin: Double,
    var yMax: Double,
    var width: Int = 0,
    var height: Int = 0
){
    val xDen : Double
        get() = width / (xMax-xMin)
    val yDen : Double
        get() = height / (yMax-yMin)

    fun expandToRatio(targetRatio: Double): Plane {
        if (!targetRatio.isFinite() || targetRatio <= 0.0) return this
        val currentRatio = (xMax - xMin) / (yMax - yMin)
        if (currentRatio < targetRatio) {
            val cx = (xMin + xMax) / 2
            val half = (yMax - yMin) * targetRatio / 2
            return copy(xMin = cx - half, xMax = cx + half)
        }
        if (currentRatio > targetRatio) {
            val cy = (yMin + yMax) / 2
            val half = (xMax - xMin) / targetRatio / 2
            return copy(yMin = cy - half, yMax = cy + half)
        }
        return this
    }
}