package ru.smak.fractal05_405_2026.domain

class Mandelbrot(
    override var nMax: Int,
    val rSquared: Double = 4.0,
    val power: Int = 2,
) : AlgebraicFractal {

    override fun isInSet(c: Complex): Float {
        val z = Complex()

        for (i in 1..nMax) {
            val result = Complex(z.re, z.im)

            repeat(power - 1) {
                result *= z
            }

            z.re = result.re
            z.im = result.im
            z += c

            if (z.modulusSquared >= rSquared)
                return (i - 1).toFloat() / nMax
        }

        return 1f
    }
}