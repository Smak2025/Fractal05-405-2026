package ru.smak.fractal05_405_2026.task10

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sign

data class Viewport(
    val xMin: Double,
    val xMax: Double,
    val yMin: Double,
    val yMax: Double,
) {
    init {
        require(listOf(xMin, xMax, yMin, yMax).all { it.isFinite() })
        require(xMax > xMin && yMax > yMin)
    }

    val width: Double get() = xMax - xMin
    val height: Double get() = yMax - yMin
    val cx: Double get() = xMin + width / 2
    val cy: Double get() = yMin + height / 2

    fun fit(w: Int, h: Int): Viewport {
        require(w > 0 && h > 0)
        val ratio = w.toDouble() / h
        return centered(cx, cy, max(width, height * ratio), ratio)
    }

    companion object {
        fun centered(x: Double, y: Double, width: Double, ratio: Double): Viewport =
            Viewport(
                x - width / 2,
                x + width / 2,
                y - width / ratio / 2,
                y + width / ratio / 2,
            )
    }
}

data class TourFrame(
    val viewport: Viewport,
    val fromKeyframe: Int,
    val toKeyframe: Int,
    val t: Double,
)

class AnimationInterpolator(
    keys: List<Viewport>,
    private val width: Int,
    private val height: Int,
) {
    private val fitted = keys.map { it.fit(width, height) }

    init {
        require(fitted.size >= 2)
        require(width > 0 && height > 0)
    }

    fun frames(count: Int): Sequence<TourFrame> {
        require(count >= fitted.size)
        val segments = fitted.lastIndex
        val times = DoubleArray(fitted.size)
        for (i in 0 until segments) {
            times[i + 1] = times[i] + (count - 1) / segments +
                if (i < (count - 1) % segments) 1 else 0
        }

        val x = Curve(fitted.map { it.cx }, times)
        val y = Curve(fitted.map { it.cy }, times)
        val logScale = Curve(fitted.map { ln(it.width) }, times)
        val ratio = width.toDouble() / height

        return sequence {
            for (i in 0 until segments) {
                val steps = (times[i + 1] - times[i]).toInt()
                yield(TourFrame(fitted[i], i, i + 1, 0.0))

                for (j in 1 until steps) {
                    val t = j.toDouble() / steps
                    yield(
                        TourFrame(
                            viewport = Viewport.centered(
                                x = x.at(i, t),
                                y = y.at(i, t),
                                width = exp(logScale.at(i, t)),
                                ratio = ratio,
                            ),
                            fromKeyframe = i,
                            toKeyframe = i + 1,
                            t = t,
                        )
                    )
                }
            }

            yield(TourFrame(fitted.last(), fitted.lastIndex - 1, fitted.lastIndex, 1.0))
        }
    }

    private class Curve(private val values: List<Double>, time: DoubleArray) {
        private val h = DoubleArray(values.size - 1) { time[it + 1] - time[it] }
        private val d = DoubleArray(values.size - 1) { (values[it + 1] - values[it]) / h[it] }
        private val m = DoubleArray(values.size) { i ->
            if (i == 0 || i == values.lastIndex || d[i - 1] == 0.0 ||
                d[i] == 0.0 || sign(d[i - 1]) != sign(d[i])
            ) {
                0.0
            } else {
                val a = 2 * h[i] + h[i - 1]
                val b = h[i] + 2 * h[i - 1]
                (a + b) / (a / d[i - 1] + b / d[i])
            }
        }

        fun at(i: Int, t: Double): Double {
            val t2 = t * t
            val t3 = t2 * t
            return values[i] +
                (3 * t2 - 2 * t3) * (values[i + 1] - values[i]) +
                (t3 - 2 * t2 + t) * h[i] * m[i] +
                (t3 - t2) * h[i] * m[i + 1]
        }
    }
}
