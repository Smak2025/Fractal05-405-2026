package ru.smak.fractal05_405_2026.domain

class Keyframe(
    plane: Plane,
    val power: Int,
    val colorScheme: ColorScheme,
    val nMax: Int,
    val rSquared: Double,
) {
    private val snapshot = plane.copy()

    fun toPlane(): Plane = snapshot.copy()
}
