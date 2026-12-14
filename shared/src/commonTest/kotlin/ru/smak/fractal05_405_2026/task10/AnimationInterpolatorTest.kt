package ru.smak.fractal05_405_2026.task10

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnimationInterpolatorTest {

    private val start = Viewport(-2.0, 1.0, -1.0, 1.0)
    private val middle = Viewport(-0.8, -0.7, -0.1, 0.0)
    private val end = Viewport(0.2, 0.4, 0.1, 0.3)

    @Test
    fun producesRequestedNumberOfFrames() {
        val frames = AnimationInterpolator(
            keys = listOf(start, middle, end),
            width = 640,
            height = 360,
        ).frames(30).toList()

        assertEquals(30, frames.size)
    }

    @Test
    fun startsAndEndsAtKeyframes() {
        val frames = AnimationInterpolator(
            keys = listOf(start, middle, end),
            width = 640,
            height = 360,
        ).frames(30).toList()

        assertViewportEquals(start.fit(640, 360), frames.first().viewport)
        assertViewportEquals(end.fit(640, 360), frames.last().viewport)
    }

    @Test
    fun keepsAspectRatioOnEveryFrame() {
        val frames = AnimationInterpolator(
            keys = listOf(start, middle, end),
            width = 640,
            height = 360,
        ).frames(45).toList()

        frames.forEach {
            assertEquals(
                640.0 / 360.0,
                it.viewport.width / it.viewport.height,
                1e-6,
            )
        }
    }

    @Test
    fun segmentsAreAssignedInOrder() {
        val frames = AnimationInterpolator(
            keys = listOf(start, middle, end),
            width = 320,
            height = 180,
        ).frames(20).toList()

        assertTrue(frames.zipWithNext().all { (a, b) ->
            a.fromKeyframe <= b.fromKeyframe
        })
        assertEquals(0, frames.first().fromKeyframe)
        assertEquals(1, frames.last().fromKeyframe)
        assertEquals(2, frames.last().toKeyframe)
    }

    private fun assertViewportEquals(expected: Viewport, actual: Viewport) {
        assertTrue(abs(expected.xMin - actual.xMin) < 1e-6)
        assertTrue(abs(expected.xMax - actual.xMax) < 1e-6)
        assertTrue(abs(expected.yMin - actual.yMin) < 1e-6)
        assertTrue(abs(expected.yMax - actual.yMax) < 1e-6)
    }
}
