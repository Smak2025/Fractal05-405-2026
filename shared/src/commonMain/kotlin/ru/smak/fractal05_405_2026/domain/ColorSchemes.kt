
package ru.smak.fractal05_405_2026.domain

import kotlin.math.cos
import kotlin.math.sin

object ColorSchemes {

    private fun channel(value: Float): Int =
        (value.coerceIn(0f, 1f) * 255f).toInt()

    private fun rgb(r: Float, g: Float, b: Float): Int =
        (0xFF shl 24) or
                (channel(r) shl 16) or
                (channel(g) shl 8) or
                channel(b)

    val Original = ColorScheme { value ->
        if (value == 1f) {
            0xFF000000.toInt()
        } else {
            val r = (cos(12f * value) + 1f) / 2f
            val g = (sin(17f * value) *
                    cos(18f * (1f - value)) + 1f) / 2f
            val b = cos(11f * value)

            rgb(r, g, b * b)
        }
    }

    val Ocean = ColorScheme { value ->
        if (value == 1f) {
            0xFF000000.toInt()
        } else {
            rgb(
                0.15f * (1f + sin(15f * value)),
                0.5f * (1f + sin(12f * value)),
                0.5f * (1f + cos(10f * value))
            )
        }
    }

    val Fire = ColorScheme { value ->
        if (value == 1f) {
            0xFF000000.toInt()
        } else {
            rgb(
                0.5f * (1f + cos(12f * value)),
                0.5f * (1f + sin(15f * value)),
                0.1f * (1f + sin(18f * value))
            )
        }
    }

    val Aurora = ColorScheme { value ->
        if (value == 1f) {
            0xFF000000.toInt()
        } else {
            rgb(
                0.5f * (1f + sin(15f * value)),
                0.5f * (1f + sin(20f * value + 2f)),
                0.5f * (1f + cos(10f * value))
            )
        }
    }
}
