package ru.smak.fractal05_405_2026.domain

interface AlgebraicFractal {
    var nMax: Int
    fun isInSet(c: Complex): Float
}