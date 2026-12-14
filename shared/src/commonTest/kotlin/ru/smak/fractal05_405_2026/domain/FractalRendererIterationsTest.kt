package ru.smak.fractal05_405_2026.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FractalRendererIterationsTest {

    private fun zoomedPlane(span: Double) = Plane(
        xMin = -0.75 - span / 2,
        xMax = -0.75 + span / 2,
        yMin = -span / 2,
        yMax = span / 2,
        width = 16,
        height = 16,
    )

    @Test
    fun rendererAppliesDynamicIterations() {
        val fractal = Mandelbrot(nMax = 200)
        val renderer = FractalRenderer(fractal)
        val plane = zoomedPlane(0.01)

        renderer.render(plane)

        val expected = Iterations.forPlane(plane)
        assertTrue(expected > 200)
        assertEquals(expected, fractal.nMax)
    }

    @Test
    fun rendererUsesCustomIterationsFunction() {
        val fractal = Mandelbrot(nMax = 200)
        val renderer = FractalRenderer(fractal, iterationsFor = { 42 })

        renderer.render(zoomedPlane(3.0))

        assertEquals(42, fractal.nMax)
    }

    @Test
    fun juliaAlsoGetsDynamicIterations() {
        val fractal = Julia(Complex(-0.8, 0.156), nMax = 200)
        val renderer = FractalRenderer(fractal)
        val plane = zoomedPlane(0.01)

        renderer.render(plane)

        assertEquals(Iterations.forPlane(plane), fractal.nMax)
    }
}