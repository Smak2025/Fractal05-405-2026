package ru.smak.fractal05_405_2026.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IterationsTest {

    private fun plane(span: Double) = Plane(
        xMin = -span / 2,
        xMax = span / 2,
        yMin = -1.0,
        yMax = 1.0,
    )

    @Test
    fun baseZoomGivesBaseCount() {
        assertEquals(200, Iterations.forPlane(plane(3.0)))
    }

    @Test
    fun zoomInIncreasesCount() {
        assertEquals(260, Iterations.forPlane(plane(1.5)))
        assertEquals(320, Iterations.forPlane(plane(0.75)))
    }

    @Test
    fun zoomOutDecreasesCount() {
        assertEquals(140, Iterations.forPlane(plane(6.0)))
    }

    @Test
    fun deepZoomIsCapped() {
        assertEquals(2000, Iterations.forPlane(plane(1e-12)))
    }

    @Test
    fun farZoomOutIsFloored() {
        assertEquals(100, Iterations.forPlane(plane(3000.0)))
    }

    @Test
    fun invalidSpanFallsBackToBase() {
        assertEquals(200, Iterations.forPlane(Plane(1.0, 1.0, -1.0, 1.0)))
        assertEquals(200, Iterations.forPlane(Plane(2.0, 1.0, -1.0, 1.0)))
    }

    @Test
    fun monotonicWithZoom() {
        val spans = listOf(12.0, 6.0, 3.0, 1.5, 0.75, 0.1, 0.001)
        val counts = spans.map { Iterations.forPlane(plane(it)) }
        assertTrue(counts.zipWithNext().all { (a, b) -> a <= b })
    }
}